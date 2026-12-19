/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.book;

import ctf.blueshark.book.ModuleGate;
import ctf.blueshark.web.Pages;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class ReflectBook {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8083"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.addServlet(new ServletHolder(new Servlet()), "/");
        context.addServlet(new ServletHolder(new JarServlet()), "/latch.jar");
        server.setHandler(context);
        server.start();
        System.out.println("blue-shark-reflect listening on " + port);
        server.join();
    }

    public static final class Servlet
    extends HttpServlet {
        private static final String HINT = "\u5148\u628a latch.jar \u62ff\u53bb\u770b\u3002\u8fd9\u672c\u4e66\u53ea\u6536 base64\uff0c\u4ee5 rO0 \u5f00\u5934\u3002";

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            Servlet.page(resp);
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            try {
                ModuleGate.examine(Servlet.body(req));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            resp.setStatus(303);
            resp.setHeader("Location", "/");
        }

        private static void page(HttpServletResponse resp) throws IOException {
            resp.setContentType("text/html; charset=utf-8");
            resp.getWriter().write(Pages.bookPage("reflect", "\u53cd\u5c04\u8981\u600e\u4e48\u7ed5\u8fc7\u5462", HINT, "/", Pages.ccForm()));
        }

        private static byte[] body(HttpServletRequest req) throws IOException {
            String text = req.getParameter("b64");
            if (text == null) {
                text = new String(req.getInputStream().readNBytes(1000000), StandardCharsets.US_ASCII);
            }
            if (!(text = text.replaceAll("\\s", "")).startsWith("rO0")) {
                throw new IllegalArgumentException("want base64");
            }
            return Base64.getMimeDecoder().decode(text);
        }
    }

    public static final class JarServlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("application/java-archive");
            resp.setHeader("Content-Disposition", "attachment; filename=\"latch.jar\"");
            try (InputStream in = ReflectBook.class.getResourceAsStream("/latch.jar");){
                if (in == null) {
                    resp.sendError(404);
                    return;
                }
                in.transferTo(resp.getOutputStream());
            }
        }
    }
}

