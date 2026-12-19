import java.lang.reflect.*;
import java.lang.invoke.*;
import java.util.*;

public class OpenModProbe {
  static Object unsafe;
  static MethodHandles.Lookup impl;

  static Object call(Object target, String method, Class<?>[] types, Object... args) throws Throwable {
    Method m = target.getClass().getMethod(method, types);
    return m.invoke(target, args);
  }

  public static void main(String[] a) throws Throwable {
    // 1) 拿 sun.misc.Unsafe (jdk.unsupported 默认 open, 无需 add-opens)
    Class<?> suc = Class.forName("sun.misc.Unsafe");
    Field f = suc.getDeclaredField("theUnsafe");
    f.setAccessible(true);
    unsafe = f.get(null);
    System.out.println("unsafe=" + unsafe);

    // 2) 用 Unsafe 读 IMPL_LOOKUP
    Field lf = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
    long off = (Long) call(unsafe, "staticFieldOffset", new Class<?>[]{Field.class}, lf);
    Object base = call(unsafe, "staticFieldBase", new Class<?>[]{Field.class}, lf);
    impl = (MethodHandles.Lookup) call(unsafe, "getObject", new Class<?>[]{Object.class, long.class}, base, off);
    System.out.println("impl modes=" + impl.lookupModes());

    // 3) 用 IMPL_LOOKUP unreflect implAddOpensToAllUnnamed(String)
    Object javaBase = String.class.getModule();
    Method iam = Module.class.getDeclaredMethod("implAddOpensToAllUnnamed", String.class);
    MethodHandle mh = impl.unreflect(iam);
    mh.invoke(javaBase, "jdk.internal.access");
    System.out.println("opened jdk.internal.access to ALL-UNNAMED");

    // 4) 模拟 examine: 普通反射 setAccessible + invoke
    Class<?> sc = Class.forName("jdk.internal.access.SharedSecrets");
    Method m = sc.getMethod("getJavaLangAccess");
    m.setAccessible(true);
    Object access = m.invoke(null);
    System.out.println("EXAMINE WOULD SUCCEED: " + access);
  }
}
