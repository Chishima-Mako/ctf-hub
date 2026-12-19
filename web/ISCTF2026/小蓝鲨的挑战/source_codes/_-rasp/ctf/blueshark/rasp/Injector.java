/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.ClassReader
 *  org.objectweb.asm.ClassVisitor
 *  org.objectweb.asm.ClassWriter
 *  org.objectweb.asm.MethodVisitor
 *  org.objectweb.asm.Opcodes
 */
package ctf.blueshark.rasp;

import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

final class Injector
implements Opcodes {
    private static final Map<String, Set<String>> SINKS = Map.ofEntries(Map.entry("java/lang/ProcessBuilder", Set.of("start")), Map.entry("java/lang/ProcessImpl", Set.of("<init>", "forkAndExec")), Map.entry("java/lang/UNIXProcess", Set.of("<init>", "forkAndExec")), Map.entry("java/lang/Runtime", Set.of("exec", "load", "loadLibrary")), Map.entry("java/lang/reflect/Method", Set.of("invoke")), Map.entry("java/lang/reflect/Field", Set.of("get", "set")), Map.entry("java/net/URLClassLoader", Set.of("<init>", "findClass", "defineClass")), Map.entry("java/lang/invoke/MethodHandles$Lookup", Set.of("defineClass", "findSpecial", "findVirtual", "findStatic", "findGetter", "findSetter")), Map.entry("java/io/FileOutputStream", Set.of("<init>", "write")), Map.entry("java/io/FileInputStream", Set.of("<init>", "read", "readAllBytes")), Map.entry("java/io/FileWriter", Set.of("<init>")), Map.entry("java/io/RandomAccessFile", Set.of("<init>")), Map.entry("java/nio/file/Files", Set.of("newOutputStream", "write", "copy", "move", "createFile", "writeString")), Map.entry("sun/nio/fs/UnixChannelFactory", Set.of("newFileChannel", "newOutputStream")), Map.entry("java/net/Socket", Set.of("connect")), Map.entry("java/net/URL", Set.of("openConnection", "openStream")), Map.entry("javax/script/ScriptEngineManager", Set.of("<init>", "getEngineByName")), Map.entry("jdk/internal/misc/Unsafe", Set.of("getObject", "getObjectVolatile", "putObject", "putObjectVolatile", "getLong", "getLongVolatile", "getInt", "getIntVolatile", "defineClass", "allocateInstance")), Map.entry("sun/misc/Unsafe", Set.of("getObject", "getObjectVolatile", "putObject", "putObjectVolatile", "getLong", "getLongVolatile", "getInt", "getIntVolatile", "defineClass", "allocateInstance")));

    private Injector() {
    }

    static byte[] guard(final String internal, byte[] original) {
        final Set<String> names = SINKS.get(internal);
        if (names == null) {
            return null;
        }
        ClassReader reader = new ClassReader(original);
        ClassWriter writer = new ClassWriter(reader, 2);
        reader.accept(new ClassVisitor(589824, (ClassVisitor)writer){

            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (mv == null || (access & 0x500) != 0 || !names.contains(name)) {
                    return mv;
                }
                final String label = internal + "#" + name;
                final boolean withReceiver = "java/lang/reflect/Method".equals(internal) && "invoke".equals(name) || "java/lang/reflect/Field".equals(internal) && "get".equals(name);
                return new MethodVisitor(this, 589824, mv){
                    private boolean done;

                    public void visitCode() {
                        super.visitCode();
                        this.inject();
                    }

                    private void inject() {
                        if (this.done) {
                            return;
                        }
                        this.done = true;
                        if (withReceiver) {
                            super.visitVarInsn(25, 0);
                        }
                        super.visitLdcInsn((Object)label);
                        super.visitMethodInsn(184, "ctf/blueshark/rasp/SharkRasp", "check", withReceiver ? "(Ljava/lang/Object;Ljava/lang/String;)V" : "(Ljava/lang/String;)V", false);
                    }
                };
            }
        }, 8);
        return writer.toByteArray();
    }
}

