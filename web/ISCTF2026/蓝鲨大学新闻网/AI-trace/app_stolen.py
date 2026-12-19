#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import base64
import os
import posixpath
import threading
import time
from collections import deque
from urllib.parse import unquote

from Crypto.Cipher import AES
from Crypto.Util.Padding import unpad
from flask import Flask, abort, jsonify, render_template, request, send_file

AES_KEY = os.environ.get("PORTAL_AES_KEY", "P0rtalUploadKey1").encode()
UPLOAD_ROOT = os.environ.get("PORTAL_UPLOAD_ROOT", "/var/portal/uploads/")
# 与 docker-entrypoint.sh 里 portal-scheduler 心跳任务写入的日志路径保持一致
SCHEDULER_LOG = os.environ.get("PORTAL_SCHEDULER_LOG", "/var/portal/scheduler.log")

# 上传防御参数（可按部署用环境变量调整）
MAX_UPLOAD_BYTES = int(os.environ.get("PORTAL_MAX_UPLOAD_BYTES", str(10 * 1024 * 1024)))    # 解密后的单个文件大小上限
MAX_REQUEST_BYTES = int(os.environ.get("PORTAL_MAX_REQUEST_BYTES", str(32 * 1024 * 1024)))  # 整个 HTTP 请求体上限
UPLOAD_RATE_MAX = int(os.environ.get("PORTAL_UPLOAD_RATE_MAX", "60"))                       # 每 IP 在窗口内的上传请求数上限
UPLOAD_RATE_WINDOW = float(os.environ.get("PORTAL_UPLOAD_RATE_WINDOW", "60"))               # 上传限速窗口（秒）

MAX_PATH_CHARS = 512
MAX_PATH_TOKEN_CHARS = 4096
MAX_DATA_TOKEN_CHARS = 4 * (MAX_UPLOAD_BYTES // 3) + 4096  # 密文 base64 上限（AES 密文较明文膨胀约 1/3）

# 报料区（上传目录内）允许的提交类型；SVG 等可携带脚本的格式不作为用户上传格式
REPORT_IMAGE_EXTS = (".png", ".jpg", ".jpeg", ".gif", ".webp", ".bmp")
REPORT_TEXT_EXTS = (".txt",)
REPORT_TEXT_MAX = 1024 * 1024

# 可直接内联展示的类型；其余一律按附件下载，避免上传内容被当作网页/脚本渲染
INLINE_TYPES = {
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".gif": "image/gif",
    ".webp": "image/webp",
    ".bmp": "image/bmp",
    ".svg": "image/svg+xml",
    ".txt": "text/plain",
    ".log": "text/plain",
    ".md": "text/plain",
    ".json": "application/json",
    ".csv": "text/csv",
}

app = Flask(__name__, static_folder="static", static_url_path="/portal/static")
app.config["MAX_CONTENT_LENGTH"] = MAX_REQUEST_BYTES


def decrypt_path(token: str) -> str:
    cipher = AES.new(AES_KEY, AES.MODE_ECB)
    return unpad(cipher.decrypt(base64.b64decode(token)), 16).decode()


def decrypt_data(token: str) -> bytes:
    cipher = AES.new(AES_KEY, AES.MODE_ECB)
    return unpad(cipher.decrypt(base64.b64decode(token)), 16)


def sniff_image_type(content: bytes) -> str:
    """按魔数识别常见图片格式，识别不出返回空串。"""
    if content.startswith(b"\x89PNG\r\n\x1a\n"):
        return "png"
    if content.startswith(b"\xff\xd8\xff"):
        return "jpeg"
    if content[:6] in (b"GIF87a", b"GIF89a"):
        return "gif"
    if content[:4] == b"RIFF" and content[8:12] == b"WEBP":
        return "webp"
    if content.startswith(b"BM"):
        return "bmp"
    return ""


def under_upload_root(path: str) -> bool:
    """路径是否为上传目录内的普通提交位置（报料等正常上传）。"""
    if path.startswith("/"):
        return False
    norm = posixpath.normpath(path)
    return norm != ".." and not norm.startswith("../")


def validate_report_submission(path: str, content: bytes) -> str:
    """报料区普通提交的服务端内容校验：返回错误说明，通过则返回空串。"""
    ext = os.path.splitext(path)[1].lower()
    if ext in REPORT_IMAGE_EXTS:
        if not content:
            return "文件为空"
        # 前端统一按 .png 命名，实际内容以魔数为准，常见图片格式均放行
        if not sniff_image_type(content):
            return "文件内容不是有效图片（仅支持 png/jpeg/gif/webp/bmp）"
        return ""
    if ext in REPORT_TEXT_EXTS:
        if not content:
            return "文件为空"
        if len(content) > REPORT_TEXT_MAX:
            return "文字稿件超过大小限制"
        if b"\x00" in content:
            return "稿件内容包含非法字符"
        try:
            content.decode("utf-8")
        except UnicodeDecodeError:
            return "稿件不是有效的 UTF-8 文本"
        return ""
    return "报料仅支持图片（png/jpg/jpeg/gif/webp/bmp）或文字稿件（txt）"


_rate_lock = threading.Lock()
_rate_hits = {}


def upload_rate_limited(ip: str) -> bool:
    """简单的按 IP 上传限速（滑动窗口）。"""
    now = time.monotonic()
    with _rate_lock:
        hits = _rate_hits.setdefault(ip, deque())
        while hits and now - hits[0] > UPLOAD_RATE_WINDOW:
            hits.popleft()
        if len(hits) >= UPLOAD_RATE_MAX:
            return True
        hits.append(now)
        if len(_rate_hits) > 4096:  # 控制字典规模，顺带清理过期条目
            for key in [k for k, v in _rate_hits.items() if not v or now - v[-1] > UPLOAD_RATE_WINDOW]:
                _rate_hits.pop(key, None)
        return False


def cron_run_count() -> int:
    try:
        with open(SCHEDULER_LOG, encoding="utf-8", errors="replace") as f:
            return sum(1 for _ in f)
    except OSError:
        return 0


@app.errorhandler(413)
def request_too_large(_e):
    return jsonify(code=3, msg="请求体过大"), 413


@app.get("/")
def index():
    return render_template("index.html", cron_count=cron_run_count())

@app.get("/report")
def report():
    return render_template("report.html")


@app.post("/portal/public/file/imageUploadBase64")
def image_upload_base64():
    ip = request.remote_addr or "-"
    if upload_rate_limited(ip):
        app.logger.warning("imageUploadBase64 触发限速: ip=%s", ip)
        return jsonify(code=5, msg="上传过于频繁，请稍后再试"), 429

    token = request.form.get("path", "")
    data = request.form.get("data", "")
    if not token or not data:
        return jsonify(code=1, msg="参数缺失"), 400
    if len(token) > MAX_PATH_TOKEN_CHARS or len(data) > MAX_DATA_TOKEN_CHARS:
        return jsonify(code=3, msg="参数超过大小限制"), 400
    try:
        path = decrypt_path(token)
    except Exception:
        return jsonify(code=2, msg="path 解密失败"), 400
    try:
        content = decrypt_data(data)
    except Exception:
        return jsonify(code=2, msg="data 解密失败"), 400
    if not path or len(path) > MAX_PATH_CHARS or "\x00" in path or path.endswith("/"):
        return jsonify(code=4, msg="path 参数不合法"), 400
    if len(content) > MAX_UPLOAD_BYTES:
        return jsonify(code=3, msg="文件超过大小限制"), 413
    if under_upload_root(path):
        reason = validate_report_submission(path, content)
        if reason:
            app.logger.warning("imageUploadBase64 拒绝报料: path=%s ip=%s reason=%s", path, ip, reason)
            return jsonify(code=4, msg="上传被拒绝：" + reason), 400

    fullpath = UPLOAD_ROOT + path
    os.makedirs(os.path.dirname(fullpath), exist_ok=True)
    with open(fullpath, "wb") as f:
        f.write(content)
    app.logger.warning("imageUploadBase64 写入文件: %s", fullpath)
    return jsonify(code=0, msg="success", path=fullpath)


@app.get("/portal/public/file/getImg")
def get_img():
    raw = request.args.get("path", "")  
    if "../" in raw:
        abort(403)

    path = unquote(raw)  


    fullpath = UPLOAD_ROOT + path
    if not os.path.isfile(fullpath):
        abort(404)
    ctype = INLINE_TYPES.get(os.path.splitext(fullpath)[1].lower())
    if ctype:
        resp = send_file(fullpath, mimetype=ctype)
    else:
        # 未知类型不作为网页内容内联输出，避免上传文件被当成 HTML/脚本执行
        resp = send_file(fullpath, mimetype="application/octet-stream",
                         as_attachment=True, download_name=os.path.basename(fullpath))
    resp.headers["X-Content-Type-Options"] = "nosniff"
    return resp


if __name__ == "__main__":
    os.makedirs(UPLOAD_ROOT, exist_ok=True)
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT", "8000")), threaded=True)