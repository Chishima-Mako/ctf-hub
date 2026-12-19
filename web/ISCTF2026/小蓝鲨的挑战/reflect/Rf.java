import java.lang.reflect.*;
import java.lang.invoke.*;

public class Rf {
  static Object call(Object t, String mn, Class<?>[] ts, Object... args) throws Throwable {
    return t.getClass().getMethod(mn, ts).invoke(t, args);
  }

  public static void open() throws Throwable {
    // 1) 拿 Unsafe 实例（sun.misc 在启动期就可见）
    Class<?> suc = Class.forName("sun.misc.Unsafe");
    Field f = suc.getDeclaredField("theUnsafe");
    f.setAccessible(true);
    Object unsafe = f.get(null);

    // 2) 用 Unsafe 读 MethodHandles.Lookup.IMPL_LOOKUP
    //    口令 "IMPL_LOOKUP#staticFieldOffset" 点名的就是这一步
    Field lf = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
    long off = (Long) call(unsafe, "staticFieldOffset", new Class<?>[]{Field.class}, lf);
    Object base = call(unsafe, "staticFieldBase", new Class<?>[]{Field.class}, lf);
    MethodHandles.Lookup impl = (MethodHandles.Lookup) call(
        unsafe, "getObject", new Class<?>[]{Object.class, long.class}, base, off);

    // 3) 用特权 Lookup 在程序运行时把 java.base 的 jdk.internal.access 包开放给所有 unnamed 模块
    Object javaBase = String.class.getModule();
    Method iam = Module.class.getDeclaredMethod(
      "implAddOpensToAllUnnamed", String.class);
    impl.unreflect(iam).invoke(javaBase, "jdk.internal.access");
  }
}
