/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.book;

import ctf.blueshark.web.Pages;
import ctf.blueshark.web.Shell;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class KleeBook {
    public static final String INSCRIPTION = "c3p0#PoolBackedDataSource";

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8082"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.addServlet(new ServletHolder(new Servlet()), "/");
        server.setHandler(context);
        server.start();
        System.out.println("blue-shark-klee listening on " + port);
        server.join();
    }

    static String nested(Object back) {
        try {
            Object value = ((Map)back.getClass().getMethod("getUserOverrides", new Class[0]).invoke(back, new Object[0])).get("word");
            return value instanceof String ? (String)value : null;
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    public static final class Servlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/html; charset=utf-8");
            resp.getWriter().write(Pages.bookPage("random", "\u53ef\u8389\u70b8\u5f39\uff01\uff01\uff01", "\u53ef\u8389\u7684\u70b8\u5f39\u4f1a\u7ed9\u4f60\u627e\u5230\u901a\u5173\u51fa\u53e3\u7684\u3002\u8fd9\u672c\u4e66\u53ea\u6536 base64\uff0c\u4ee5 rO0 \u5f00\u5934\u3002", "/", Pages.ccForm()));
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            try {
                Object back;
                try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(Servlet.body(req)));){
                    back = in.readObject();
                }
                if (KleeBook.INSCRIPTION.equals(KleeBook.nested(back))) {
                    Shell.submit("random", KleeBook.INSCRIPTION.getBytes(StandardCharsets.UTF_8));
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            resp.setStatus(303);
            resp.setHeader("Location", "/");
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
}

