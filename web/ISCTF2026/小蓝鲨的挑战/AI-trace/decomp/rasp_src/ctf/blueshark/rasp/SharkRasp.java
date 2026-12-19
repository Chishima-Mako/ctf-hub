/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.rasp;

import ctf.blueshark.rasp.Injector;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;
import java.util.Set;

public final class SharkRasp {
    private static final Set<String> GUARDED = Set.of("java/lang/ProcessBuilder", "java/lang/ProcessImpl", "java/lang/UNIXProcess", "java/lang/Runtime", "java/lang/reflect/Method", "java/lang/reflect/Field", "java/lang/invoke/MethodHandles$Lookup", "java/io/FileOutputStream", "java/io/FileInputStream", "java/io/FileWriter", "java/io/RandomAccessFile", "java/nio/file/Files", "sun/nio/fs/UnixChannelFactory", "java/net/Socket", "java/net/URL", "java/net/URLClassLoader", "javax/script/ScriptEngineManager", "jdk/internal/misc/Unsafe", "sun/misc/Unsafe");
    private static final ThreadLocal<Boolean> HIT = new ThreadLocal();

    public static void premain(String args, Instrumentation inst) {
        inst.addTransformer(new Guard(), true);
    }

    public static void agentmain(String args, Instrumentation inst) {
        SharkRasp.premain(args, inst);
    }

    public static void check(String what) {
        SharkRasp.check(null, what);
    }

    public static void check(Object receiver, String what) {
        if (SharkRasp.trusted()) {
            return;
        }
        if (SharkRasp.inBookThree() && SharkRasp.moduleTool(receiver, what)) {
            return;
        }
        throw new SecurityException("shark-rasp: text only, refused " + what);
    }

    public static boolean hitHidden() {
        return Boolean.TRUE.equals(HIT.get());
    }

    public static void resetHidden() {
        HIT.set(Boolean.FALSE);
    }

    private static boolean inBookThree() {
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            if (!"ctf.blueshark.book.ModuleGate".equals(frame.getClassName()) || !"examine".equals(frame.getMethodName())) continue;
            return true;
        }
        return false;
    }

    private static boolean moduleTool(Object receiver, String what) {
        if (receiver instanceof Method) {
            Method method = (Method)receiver;
            String owner = method.getDeclaringClass().getName();
            if ("jdk.internal.access.SharedSecrets".equals(owner) && "getJavaLangAccess".equals(method.getName())) {
                HIT.set(Boolean.TRUE);
                return true;
            }
            return "java.lang.invoke.MethodHandles$Lookup".equals(owner) || "sun.misc.Unsafe".equals(owner);
        }
        if (receiver instanceof Field) {
            Field field = (Field)receiver;
            return "sun.misc.Unsafe".equals(field.getDeclaringClass().getName()) && "theUnsafe".equals(field.getName());
        }
        return "sun/misc/Unsafe#getObject".equals(what) || "java/lang/invoke/MethodHandles$Lookup#findVirtual".equals(what);
    }

    private static boolean trusted() {
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String name = frame.getClassName();
            if (name.startsWith("java.") || name.startsWith("jdk.") || name.startsWith("sun.") || name.startsWith("com.sun.") || name.startsWith("org.eclipse.jetty.") || name.startsWith("jakarta.") || name.startsWith("ctf.blueshark.")) continue;
            return false;
        }
        return true;
    }

    private static final class Guard
    implements ClassFileTransformer {
        private Guard() {
        }

        @Override
        public byte[] transform(Module module, ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain domain, byte[] buf) {
            if (className == null || !GUARDED.contains(className)) {
                return null;
            }
            try {
                return Injector.guard(className, buf);
            }
            catch (Throwable ignored) {
                return null;
            }
        }
    }
}

