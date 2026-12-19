/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.web;

import ctf.blueshark.Lobby;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Pages {
    private Pages() {
    }

    public static String index() {
        Map<String, Boolean> progress = Pages.progress();
        boolean open = Pages.open();
        return "<!doctype html>\n<html lang=\"zh\">\n<head>\n<meta charset=\"utf-8\">\n<title>\u5c0f\u84dd\u9ca8\u7684\u4e66\u5c4b</title>\n<style>\n  body{margin:0;min-height:100vh;color:#f3e6cf;font-family:Georgia,serif;\n       background:radial-gradient(circle at 50%% 18%%,#2a2118 0,#140e0a 46%%,#0a0705 100%%)}\n  header{padding:46px 8vw 0;text-align:center}\n  h1{margin:0;font-weight:normal;letter-spacing:.42em;font-size:1.7rem;color:#f6e7c1}\n  p.lead{color:#b7a78f;max-width:36rem;margin:12px auto 0;line-height:1.7}\n  .room{padding:34px 4vw 0}\n  .shelf{display:flex;justify-content:center;align-items:flex-start;gap:34px;padding:46px 20px 30px;flex-wrap:wrap}\n  a.tome{position:relative;display:block;width:230px;height:168px;text-decoration:none;color:#3a2a14;overflow:visible;border-radius:3px;box-sizing:border-box;transition:transform .15s ease}\n  a.tome:hover{transform:translateY(-8px)}\n  a.tome .board{position:absolute;inset:0;border-radius:3px;box-shadow:0 16px 22px rgba(0,0,0,.5)}\n  a.tome .edge{position:absolute;top:7px;bottom:7px;width:9px;\n               background:repeating-linear-gradient(90deg,#f4ecd8 0 1px,#e4d3ae 1px 2px)}\n  a.tome .edge.l{left:8px} a.tome .edge.r{right:8px}\n  a.tome .leaf{position:absolute;top:7px;bottom:7px;width:42%%;box-sizing:border-box;padding:12px 9px;\n               background:#fbf6ea;display:flex;flex-direction:column;justify-content:space-between;\n               box-shadow:inset 0 0 10px rgba(90,60,20,.18)}\n  a.tome .leaf.left{left:16px;border-radius:2px 0 0 2px}\n  a.tome .leaf.right{right:16px;border-radius:0 2px 2px 0}\n  a.tome .leaf::before{content:\"\";position:absolute;left:8px;right:8px;top:30px;bottom:14px;\n                       background-image:repeating-linear-gradient(180deg,transparent 0 5px,rgba(80,60,30,.16) 6px)}\n  a.tome strong{position:relative;font-size:.92rem;line-height:1.35}\n  a.tome em{position:relative;font-style:italic;font-size:.75rem;color:#8a6a3a}\n  a.tome .ribbon{position:absolute;top:7px;left:49%%;width:8px;height:126%%;\n                 clip-path:polygon(0 0,100%% 0,100%% 84%%,50%% 100%%,0 84%%)}\n  a.cc .board{background:#24506f} a.cc .ribbon{background:#9fd0ea}\n  a.random .board{background:#2c5a40} a.random .ribbon{background:#b7e6c6}\n  a.reflect .board{background:#6b5420} a.reflect .ribbon{background:#f0d78a}\n  a.got .board{box-shadow:0 0 0 2px #d4a24a, 0 16px 22px rgba(0,0,0,.5)}\n  a.got em{color:#8a5a12;font-style:normal}\n  .plinth{height:26px;margin:0 6vw;border-radius:3px;\n          background:linear-gradient(#6b4a2a,#3d2814 55%%,#2a1b0e);\n          box-shadow:0 10px 18px rgba(0,0,0,.5), inset 0 2px 0 rgba(255,255,255,.2)}\n  .door{display:block;margin:26px auto 0;width:min(460px,86vw);text-align:center;text-decoration:none;\n         color:#6d6256;border:1px solid #3a2c20;border-radius:8px 8px 2px 2px;padding:18px;\n         background:repeating-linear-gradient(90deg,#241910,#241910 22px,#1c140d 22px,#1c140d 26px)}\n  .door.open{color:#ffe7b0;border-color:#d4a24a;\n              background:radial-gradient(circle at 50%% 40%%,#6b4a1e,#2a1b0c 70%%);\n              box-shadow:0 0 24px rgba(212,162,74,.35)}\n  .dim{pointer-events:none}\n  footer{padding:30px 8vw 46px;color:#7d6d5c;font-size:.85rem;text-align:center}\n</style>\n</head>\n<body>\n<header>\n  <h1>\u5c0f\u84dd\u9ca8\u7684\u4e66\u5c4b</h1>\n  <p class=\"lead\">\u684c\u4e0a\u644a\u7740\u4e09\u672c\u4e66\u3002\u70b9\u5f00\u4e00\u672c\uff0c\u91cc\u9762\u662f\u8fd9\u4e00\u5173\u8981\u4f60\u4ea4\u7684\u4e1c\u897f\u3002\u4e09\u672c\u90fd\u70b9\u5934\uff0c\u6697\u95e8\u624d\u4f1a\u5f00\uff0c\u65d7\u5c31\u5199\u5728\u95e8\u4e0a\u3002</p>\n</header>\n<div class=\"room\">\n  <section class=\"shelf\">\n    %s\n    %s\n    %s\n  </section>\n  <div class=\"plinth\"></div>\n  %s\n</div>\n<footer>\u4e66\u5c4b\u53ea\u6536\u6587\u5b57\u3002\u4f1a\u54ac\u4eba\u7684\u4e1c\u897f\uff0c\u95e8\u53e3\u5c31\u88ab\u62e6\u4e0b\u4e86\u3002</footer>\n</body></html>\n\n".formatted(Pages.book("cc", "\u4f60\u771f\u7684\u4f1a CC \u94fe\u5417", progress), Pages.book("random", "\u53ef\u8389\u70b8\u5f39\uff01\uff01\uff01", progress), Pages.book("reflect", "\u53cd\u5c04\u8981\u600e\u4e48\u7ed5\u8fc7\u5462", progress), Pages.door(open));
    }

    private static String book(String id, String title, Map<String, Boolean> progress) {
        boolean got = Boolean.TRUE.equals(progress.get(id));
        return "<a class=\"tome %s%s\" href=\"%s\">\n  <i class=\"board\"></i>\n  <i class=\"edge l\"></i><i class=\"edge r\"></i>\n  <span class=\"leaf left\"><strong>%s</strong></span>\n  <i class=\"ribbon\"></i>\n  <span class=\"leaf right\"><em>%s</em></span>\n</a>\n".formatted(id, got ? " got" : "", Pages.where(id), title, got ? "\u5df2\u6536\u4e0b" : "\u672a\u70b9\u4eae");
    }

    private static String where(String id) {
        return "/" + id + "/";
    }

    private static String door(boolean open) {
        if (!open) {
            return "<a class=\"door dim\">\u6697\u95e8\u8fd8\u5173\u7740 \u00b7 \u4e09\u672c\u4e66\u90fd\u8fd8\u6ca1\u70b9\u5934</a>\n";
        }
        return "<div class=\"door open\"><code>%s</code></div>\n".formatted(Pages.escape(Pages.flag()));
    }

    public static String bookPage(String id, String title, String hint, String endpoint, String form) {
        return "<!doctype html>\n<html lang=\"zh\"><head><meta charset=\"utf-8\"><title>%s</title>\n<style>\n  body{margin:0;min-height:100vh;color:#f3e6cf;font-family:Georgia,serif;display:flex;align-items:center;justify-content:center;background:radial-gradient(circle at 50%% 0,#2a2118,#0e0a07 70%%)}\n  main{width:min(640px,90vw);background:#1c140e;border:1px solid #6b4a2a;border-radius:10px;padding:36px 40px;box-shadow:0 24px 40px rgba(0,0,0,.5)}\n  a{color:#e0b15a}\n  h1{font-weight:normal;letter-spacing:.08em;text-align:center}\n  form{margin-top:22px}\n  textarea,input[type=file],input[type=text]{display:block;width:100%%;box-sizing:border-box;margin:8px 0 14px;background:#120e0a;color:#f3e6cf;border:1px solid #6b4a2a;border-radius:4px;padding:8px}\n  textarea{min-height:120px}\n  button{background:#d4a24a;color:#2a1b0c;border:0;padding:9px 18px;cursor:pointer;border-radius:3px}\n  code{color:#e7c98a}\n</style></head>\n<body>\n<main>\n<p><a href=\"%s\">\u2190 \u56de\u4e66\u5c4b</a></p>\n<h1>%s</h1>\n<p>%s</p>\n%s\n</main>\n</body></html>\n".formatted(title, Pages.home(id), title, hint, form);
    }

    private static String home(String id) {
        return "/";
    }

    private static boolean lobby() {
        try {
            Class.forName("ctf.blueshark.Shelf");
            return true;
        }
        catch (ClassNotFoundException missing) {
            return false;
        }
    }

    private static Map<String, Boolean> progress() {
        if (!Pages.lobby()) {
            return Pages.remoteProgress();
        }
        try {
            return (Map)Class.forName("ctf.blueshark.Shelf").getMethod("progress", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ReflectiveOperationException e) {
            return Map.of();
        }
    }

    private static boolean open() {
        if (!Pages.lobby()) {
            return Lobby.open();
        }
        try {
            return (Boolean)Class.forName("ctf.blueshark.Shelf").getMethod("open", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static String flag() {
        try {
            return (String)Class.forName("ctf.blueshark.Shelf").getMethod("flag", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ReflectiveOperationException e) {
            return "";
        }
    }

    private static Map<String, Boolean> remoteProgress() {
        LinkedHashMap<String, Boolean> out = new LinkedHashMap<String, Boolean>();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(Lobby.base() + "/progress")).timeout(Duration.ofSeconds(3L)).GET().build();
            String body = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body();
            for (String part : body.trim().split(" ")) {
                int eq = part.indexOf(61);
                if (eq <= 0) continue;
                out.put(part.substring(0, eq), "1".equals(part.substring(eq + 1)));
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return out;
    }

    public static String ccForm() {
        return "<form method=\"post\" action=\"\">\n  <label>\u5e8f\u5217\u5316\u6570\u636e\u7684 base64</label>\n  <textarea name=\"b64\" placeholder=\"rO0AB...\"></textarea>\n  <button type=\"submit\">\u6295\u8fdb\u8fd9\u672c\u4e66</button>\n</form>\n";
    }

    public static String reflectForm() {
        return "<form method=\"post\" action=\"\">\n  <label>\u5e8f\u5217\u5316\u6570\u636e\u7684 base64</label>\n  <textarea name=\"b64\" placeholder=\"rO0AB...\"></textarea>\n  <button type=\"submit\">\u4ea4\u7ed9\u8fd9\u672c\u4e66</button>\n</form>\n<p><a href=\"latch.jar\">latch.jar</a></p>\n";
    }

    public static String plain(String body) {
        return "<!doctype html><html lang=\"zh\"><head><meta charset=\"utf-8\">\n<style>\n  body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;background:radial-gradient(circle at 50%% 0,#2a2118,#0e0a07 70%%);color:#f3e6cf;font-family:Georgia,serif}\n  main{width:min(560px,88vw);text-align:center;background:#1c140e;border:1px solid #6b4a2a;border-radius:10px;padding:40px;box-shadow:0 24px 40px rgba(0,0,0,.5)}\n  pre{white-space:pre-wrap;font-family:ui-monospace,monospace;font-size:1rem}\n  a{color:#e0b15a}\n</style></head>\n<body><main><pre>%s</pre><p><a href=\"/\">\u56de\u4e66\u67b6</a></p></main></body></html>\n".formatted(Pages.escape(body));
    }

    static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

