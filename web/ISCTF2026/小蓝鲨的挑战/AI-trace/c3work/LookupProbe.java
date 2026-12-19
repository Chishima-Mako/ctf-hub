import java.lang.reflect.*;
import java.lang.invoke.*;
import jdk.internal.misc.Unsafe;
public class LookupProbe {
  static Unsafe u;
  static {
    try {
      Field f = Unsafe.class.getDeclaredField("theUnsafe");
      f.setAccessible(true);
      u = (Unsafe) f.get(null);
    } catch (Throwable t) { System.out.println("unsafe fail " + t); }
  }
  public static void main(String[] a) throws Throwable {
    // 1) 读 MethodHandles.Lookup.IMPL_LOOKUP
    Field lf = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
    long off = u.staticFieldOffset(lf);
    Object base = u.staticFieldBase(lf);
    MethodHandles.Lookup impl = (MethodHandles.Lookup) u.getObject(base, off);
    System.out.println("IMPL_LOOKUP=" + impl + " modes=" + impl.lookupModes());
    // 2) 用它 unreflect SharedSecrets.getJavaLangAccess
    Class<?> s = Class.forName("jdk.internal.access.SharedSecrets");
    Method m = s.getDeclaredMethod("getJavaLangAccess");
    MethodHandle mh = impl.unreflect(m);
    Object access = mh.invoke();
    System.out.println("JavaLangAccess via IMPL_LOOKUP=" + access);
  }
}
