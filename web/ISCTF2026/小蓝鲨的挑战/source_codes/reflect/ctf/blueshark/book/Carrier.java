/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.book;

import java.io.ObjectInputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;

public final class Carrier
implements Serializable {
    private static final long serialVersionUID = 1L;
    private final byte[] code;

    public Carrier(byte[] code) {
        this.code = code;
    }

    private void readObject(ObjectInputStream in) throws Exception {
        in.defaultReadObject();
        String name = Carrier.name(this.code);
        Class<?> type = new Loader().define(name, this.code);
        type.getMethod("open", new Class[0]).invoke(null, new Object[0]);
    }

    static String name(byte[] code) {
        if (code == null || code.length < 10 || (code[0] & 0xFF) != 202 || (code[1] & 0xFF) != 254) {
            throw new IllegalArgumentException("not a class");
        }
        int count = Carrier.u2(code, 8);
        String[] utf = new String[count];
        int[] className = new int[count];
        int p = 10;
        block8: for (int i = 1; i < count && p < code.length; ++i) {
            int tag = code[p++] & 0xFF;
            switch (tag) {
                case 1: {
                    int n = Carrier.u2(code, p);
                    utf[i] = new String(code, p += 2, n, StandardCharsets.UTF_8);
                    p += n;
                    continue block8;
                }
                case 7: {
                    className[i] = Carrier.u2(code, p);
                    p += 2;
                    continue block8;
                }
                case 8: 
                case 16: 
                case 19: 
                case 20: {
                    p += 2;
                    continue block8;
                }
                case 15: {
                    p += 3;
                    continue block8;
                }
                case 3: 
                case 4: 
                case 9: 
                case 10: 
                case 11: 
                case 12: 
                case 17: 
                case 18: {
                    p += 4;
                    continue block8;
                }
                case 5: 
                case 6: {
                    p += 8;
                    ++i;
                    continue block8;
                }
                default: {
                    throw new IllegalArgumentException("bad class");
                }
            }
        }
        int thisClass = Carrier.u2(code, p + 2);
        int nameIndex = className[thisClass];
        String binary = utf[nameIndex];
        if (binary.indexOf(47) >= 0 || !binary.matches("[A-Za-z][A-Za-z0-9]{0,40}")) {
            throw new IllegalArgumentException("plain name only");
        }
        return binary;
    }

    private static int u2(byte[] code, int p) {
        return (code[p] & 0xFF) << 8 | code[p + 1] & 0xFF;
    }

    static final class Loader
    extends ClassLoader {
        Loader() {
            super(Carrier.class.getClassLoader());
        }

        Class<?> define(String name, byte[] code) {
            return this.defineClass(name, code, 0, code.length);
        }
    }
}

