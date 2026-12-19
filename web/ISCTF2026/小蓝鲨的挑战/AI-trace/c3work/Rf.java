import java.lang.reflect.*;
import java.lang.invoke.*;

public class Rf {
  static Object call(Object t, String mn, Class<?>[] ts, Object... args) throws Throwable {
    return t.getClass().getMethod(mn, ts).invoke(t, args);
  }

  public static void open() throws Throwable {
    // 1) sun.misc.Unsafe (jdk.unsupported 默认 open)
    Class<?> suc = Class.forName("sun.misc.Unsafe");
    Field f = suc.getDeclaredField("theUnsafe");
    f.setAccessible(true);
    Object unsafe = f.get(null);

    // 2) Unsafe 读 MethodHandles.Lookup.IMPL_LOOKUP (inscription: IMPL_LOOKUP#staticFieldOffset)
    Field lf = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
    long off = (Long) call(unsafe, "staticFieldOffset", new Class<?>[]{Field.class}, lf);
    Object base = call(unsafe, "staticFieldBase", new Class<?>[]{Field.class}, lf);
    MethodHandles.Lookup impl = (MethodHandles.Lookup) call(unsafe, "getObject", new Class<?>[]{Object.class, long.class}, base, off);

    // 3) 用特权 Lookup unreflect implAddOpensToAllUnnamed, 把 jdk.internal.access 开放给所有 unnamed
    Object javaBase = String.class.getModule();
    Method iam = Module.class.getDeclaredMethod("implAddOpensToAllUnnamed", String.class);
    impl.unreflect(iam).invoke(javaBase, "jdk.internal.access");
  }
}
