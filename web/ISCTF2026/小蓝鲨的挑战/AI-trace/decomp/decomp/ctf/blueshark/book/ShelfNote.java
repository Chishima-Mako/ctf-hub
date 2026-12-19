/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.web.Shell
 */
package ctf.blueshark.book;

import ctf.blueshark.web.Shell;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;

public final class ShelfNote
implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final ThreadLocal<Boolean> SPOKEN = ThreadLocal.withInitial(() -> Boolean.FALSE);
    public static final String INSCRIPTION = "FactoryTransformer#InstantiateFactory";
    private byte[] spoken = "FactoryTransformer#InstantiateFactory".getBytes(StandardCharsets.UTF_8);

    public ShelfNote() {
        SPOKEN.set(Boolean.TRUE);
    }

    public static boolean spoken() {
        boolean hit = Boolean.TRUE.equals(SPOKEN.get());
        SPOKEN.remove();
        return hit;
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
    }

    public String deliver() {
        return Shell.submit((String)"cc", (byte[])this.spoken);
    }
}
