/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.book.Carrier
 *  ctf.blueshark.web.Shell
 */
package ctf.blueshark.book;

import ctf.blueshark.book.Carrier;
import ctf.blueshark.web.Shell;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

public final class ModuleGate {
    public static final String INSCRIPTION = "IMPL_LOOKUP#staticFieldOffset";
    public static final String TARGET = "jdk.internal.access.SharedSecrets";
    public static final String METHOD = "getJavaLangAccess";

    private ModuleGate() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static String examine(byte[] raw) throws Exception {
        if (raw == null) return "need a payload";
        if (raw.length < 4) return "need a payload";
        if (raw.length > 20000) {
            return "need a payload";
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(raw));){
            if (!(in.readObject() instanceof Carrier)) {
                String string = "not a Carrier";
                return string;
            }
        }
        catch (ClassNotFoundException missing) {
            return "that class is not here";
        }
        catch (IllegalArgumentException bad) {
            return bad.getMessage();
        }
        try {
            Class<?> secrets = Class.forName(TARGET);
            Method method = secrets.getMethod(METHOD, new Class[0]);
            method.setAccessible(true);
            Object access = method.invoke(null, new Object[0]);
            if (access != null) return Shell.submit((String)"reflect", (byte[])INSCRIPTION.getBytes(StandardCharsets.UTF_8));
            return "still closed";
        }
        catch (Throwable closed) {
            return "still closed";
        }
    }
}
