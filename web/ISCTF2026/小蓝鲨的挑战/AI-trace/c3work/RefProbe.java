import java.lang.reflect.*;
public class RefProbe {
  public static void main(String[] a) throws Exception {
    // 直接尝试 examine 要做的那一步
    try {
      Class<?> s = Class.forName("jdk.internal.access.SharedSecrets");
      Method m = s.getMethod("getJavaLangAccess");
      m.setAccessible(true);
      Object access = m.invoke(null);
      System.out.println("DIRECT OK: " + access);
    } catch (Throwable t) {
      System.out.println("DIRECT FAIL: " + t.getClass().getName() + ": " + t.getMessage());
    }
    // 经典绕法: 通过 Unsafe 拿到 Module.implAddOpens 或改 Module 的 descriptor
    try {
      Class<?> mod = Class.forName("java.lang.Module");
      for (Method m : mod.getDeclaredMethods()) {
        if (m.getName().toLowerCase().contains("addopen") || m.getName().toLowerCase().contains("opmodule"))
          System.out.println("Module method: " + m);
      }
    } catch (Throwable t) { System.out.println("Module introspect fail: " + t); }
  }
}
