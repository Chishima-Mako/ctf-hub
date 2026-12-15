#!/bin/sh
# 非 root 用户态“定时任务”（平台 --user 10001 下无法运行 root crond）。
#
# 保持原题 /etc/cron.d 语义中与解法相关的部分：
#   * 每行 6 个字段：分 时 日 月 周 用户 命令
#   * 5 个时间字段按当前 UTC 时间做匹配（支持 *、n、a-b、a-b/s、列表）
#   * 任务文件名含“.”的一律跳过（对应 cron.d 忽略带点文件名）
#   * 文件最后一行若没有换行结尾，read 读不到，天然被跳过
#   * 命令以当前用户（10001）执行；stdout/stderr 追加到 jobs/<任务名>.out
#
# 调度目录 /tmp/portal/scheduler.d 由任意文件写入漏洞可达；脚本本身可读，
# 但不含 flag 路径。

DIR=/tmp/portal/scheduler.d
OUT=/tmp/portal/jobs
LOG=/tmp/portal/scheduler.log

mkdir -p "$DIR" "$OUT" 2>/dev/null || true

# match_field <spec> <value> <max>
match_field() {
    spec=$1
    val=$2
    max=$3
    oldifs=$IFS
    IFS=,
    for part in $spec; do
        IFS=$oldifs
        case "$part" in
            '*') IFS=$oldifs; return 0 ;;
        esac
        range=$part
        step=1
        case "$part" in
            */*)
                range=${part%/*}
                step=${part#*/}
                ;;
        esac
        case "$range" in
            '*') lo=0; hi=$max ;;
            *-*) lo=${range%-*}; hi=${range#*-} ;;
            *)   lo=$range; hi=$range ;;
        esac
        case "$lo" in ''|*[!0-9]*) IFS=$oldifs; return 1 ;; esac
        case "$hi" in ''|*[!0-9]*) IFS=$oldifs; return 1 ;; esac
        case "$step" in ''|*[!0-9]*) step=1 ;; esac
        # 10# 避免 08/09 被 ash 当成非法八进制
        lo=$((10#$lo))
        hi=$((10#$hi))
        step=$((10#$step))
        [ "$step" -ge 1 ] 2>/dev/null || step=1
        i=$lo
        while [ "$i" -le "$hi" ]; do
            if [ "$i" -eq "$val" ]; then
                IFS=$oldifs
                return 0
            fi
            i=$((i + step))
        done
        IFS=,
    done
    IFS=$oldifs
    return 1
}

last_min=''
while :; do
    now_key=$(date -u +%Y%m%d%H%M)
    if [ "$now_key" != "$last_min" ]; then
        last_min=$now_key

        # 10# 避免 08/09 被 ash 当成非法八进制
        cur_min=$((10#$(date -u +%M)))
        cur_hour=$((10#$(date -u +%H)))
        cur_dom=$((10#$(date -u +%d)))
        cur_mon=$((10#$(date -u +%m)))
        cur_dow=$((10#$(date -u +%w)))

        # 每分钟一行心跳，首页“定时任务已执行 N 次”依赖它。
        # 同一行带上调度器自身路径与目录：这是运维日志的正常自描述，也是选手在
        # 只读根环境下定位“执行原语”的线索；其中不含任何 flag 路径。
        echo "run $(date -u +%Y-%m-%dT%H:%M:%SZ) uid=$(id -u) scheduler=/opt/scheduler.sh dir=$DIR jobs=$OUT" >> "$LOG"

        for f in "$DIR"/*; do
            [ -f "$f" ] || continue
            base=${f##*/}
            case "$base" in
                *.*) continue ;;   # cron.d 规则：文件名带点不加载
            esac

            while IFS= read -r line; do
                printf '%s\n' "$line" | {
                    # 本块是管道子 shell：关闭路径名展开，避免 match_field 里
                    # 未加引号的 $spec 把 "*" 展开成当前目录文件名
                    set -f
                    # 外层 while 用了 IFS= read，ash 里 IFS 可能为空；这里显式
                    # 用空格+制表符分隔字段（与 cron.d 一致）
                    IFS=$(printf ' \t') read -r f_min f_hour f_dom f_mon f_dow f_user cmd || exit 0
                    case "$f_min" in ''|'#'*) exit 0 ;; esac
                    [ -n "$cmd" ] || exit 0

                    match_field "$f_min"  "$cur_min"  59 || exit 0
                    match_field "$f_hour" "$cur_hour" 23 || exit 0
                    match_field "$f_dom"  "$cur_dom"  31 || exit 0
                    match_field "$f_mon"  "$cur_mon"  12 || exit 0
                    if ! match_field "$f_dow" "$cur_dow" 7; then
                        [ "$cur_dow" -eq 0 ] || exit 0
                        match_field "$f_dow" 7 7 || exit 0
                    fi

                    out="$OUT/$base.out"
                    /bin/sh -c "$cmd" >> "$out" 2>&1
                }
            done < "$f"
        done
    fi
    sleep 10
done
