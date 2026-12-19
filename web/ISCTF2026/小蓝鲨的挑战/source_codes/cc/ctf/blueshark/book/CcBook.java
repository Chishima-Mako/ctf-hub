/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.book;

import ctf.blueshark.book.SerialKiller;
import ctf.blueshark.book.ShelfNote;
import ctf.blueshark.web.Pages;
import ctf.blueshark.web.Shell;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class CcBook {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.addServlet(new ServletHolder(new Servlet()), "/");
        server.setHandler(context);
        server.start();
        System.out.println("blue-shark-cc listening on " + port);
        server.join();
    }

    public static final class Servlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/html; charset=utf-8");
            resp.getWriter().write(Pages.bookPage("cc", "\u4f60\u771f\u7684\u4f1a CC \u94fe\u5417", "\u8fd9\u672c\u4e66\u53ea\u6536 base64\uff0c\u4ee5 rO0 \u5f00\u5934\u3002\u9ed1\u540d\u5355\u5f00\u7740\u3002", "/", Pages.ccForm()));
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            try {
                byte[] raw = Servlet.body(req);
                Object obj = SerialKiller.deserialize(raw);
                if (obj instanceof ShelfNote) {
                    ShelfNote note = (ShelfNote)obj;
                    note.deliver();
                } else if (ShelfNote.spoken()) {
                    Shell.submit("cc", "FactoryTransformer#InstantiateFactory".getBytes(StandardCharsets.UTF_8));
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            Servlet.shelf(resp);
        }

        private static void shelf(HttpServletResponse resp) {
            resp.setStatus(303);
            resp.setHeader("Location", "/");
        }

        private static byte[] body(HttpServletRequest req) throws Exception {
            String text = req.getParameter("b64");
            if (text == null) {
                text = new String(req.getInputStream().readNBytes(1000000), StandardCharsets.US_ASCII);
            }
            if (!(text = text.replaceAll("\\s", "")).startsWith("rO0")) {
                throw new IllegalArgumentException("want base64, it starts with rO0");
            }
            return Base64.getMimeDecoder().decode(text);
        }
    }
}

