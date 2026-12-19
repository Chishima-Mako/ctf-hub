/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark;

import ctf.blueshark.Shelf;
import ctf.blueshark.web.Pages;
import ctf.blueshark.web.SceneServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class Bookshop {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.setContextPath("/");
        context.addServlet(new ServletHolder(new IndexServlet()), "/");
        context.addServlet(new ServletHolder(new OfferServlet()), "/offer");
        context.addServlet(new ServletHolder(new DoorServlet()), "/door");
        context.addServlet(new ServletHolder(new ProgressServlet()), "/progress");
        context.addServlet(new ServletHolder(new SceneServlet()), "/static/*");
        ServletHolder gate = new ServletHolder(new GateServlet());
        for (String book : new String[]{"cc", "random", "reflect"}) {
            context.addServlet(gate, "/" + book);
            context.addServlet(gate, "/" + book + "/*");
        }
        server.setHandler(context);
        server.start();
        System.out.println("blue-shark-lobby listening on " + port);
        server.join();
    }

    public static final class IndexServlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/html; charset=utf-8");
            resp.getWriter().write(Pages.index());
        }
    }

    public static final class OfferServlet
    extends HttpServlet {
        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            String book = req.getParameter("book");
            String text = req.getParameter("text");
            if (text == null) {
                text = new String(req.getInputStream().readNBytes(200), StandardCharsets.UTF_8);
            }
            resp.setContentType("text/plain; charset=utf-8");
            resp.getWriter().write(Shelf.offer(book, text));
        }
    }

    public static final class DoorServlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/plain; charset=utf-8");
            resp.getWriter().write(Shelf.open() ? "open" : "shut");
        }
    }

    public static final class ProgressServlet
    extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            StringBuilder line = new StringBuilder();
            Shelf.progress().forEach((book, got) -> line.append((String)book).append(got != false ? "=1 " : "=0 "));
            resp.setContentType("text/plain; charset=utf-8");
            resp.getWriter().write(line.toString().trim());
        }
    }

    public static final class GateServlet
    extends HttpServlet {
        private static final Map<String, Integer> PORTS = Map.of("cc", 8081, "random", 8082, "reflect", 8083);

        @Override
        protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            Integer port;
            String uri = req.getRequestURI();
            String book = uri.substring(1);
            int slash = book.indexOf(47);
            String rest = "/";
            if (slash >= 0) {
                rest = book.substring(slash);
                book = book.substring(0, slash);
            }
            if ((port = PORTS.get(book)) == null) {
                resp.sendError(404);
                return;
            }
            String query = req.getQueryString();
            URI target = URI.create("http://127.0.0.1:" + port + rest + (String)(query == null ? "" : "?" + query));
            byte[] body = req.getInputStream().readNBytes(2000000);
            HttpRequest.Builder builder = HttpRequest.newBuilder(target).timeout(Duration.ofSeconds(90L)).method(req.getMethod(), body.length == 0 ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body));
            String type = req.getContentType();
            if (type != null) {
                builder.header("Content-Type", type);
            }
            try {
                HttpResponse<byte[]> answer = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build().send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
                answer.headers().firstValue("content-type").ifPresent(resp::setContentType);
                answer.headers().firstValue("location").ifPresent(loc -> resp.setHeader("Location", GateServlet.publicLocation(loc)));
                resp.setStatus(answer.statusCode());
                resp.getOutputStream().write(answer.body());
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                resp.sendError(502);
            }
            catch (IOException e) {
                resp.sendError(502);
            }
        }

        private static String publicLocation(String loc) {
            try {
                URI uri = URI.create(loc);
                if (uri.getHost() == null) {
                    return loc;
                }
                String path = uri.getRawPath();
                return path == null || path.isEmpty() ? "/" : path;
            }
            catch (IllegalArgumentException e) {
                return "/";
            }
        }
    }
}

