/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.book;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.util.regex.Pattern;

public final class SerialKiller
extends ObjectInputStream {
    private static final Pattern[] BLACKLIST = new Pattern[]{Pattern.compile("org\\.apache\\.commons\\.collections\\.Transformer$"), Pattern.compile("org\\.apache\\.commons\\.collections\\.functors\\.InvokerTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections\\.functors\\.ChainedTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections\\.functors\\.ConstantTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections\\.functors\\.InstantiateTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections4\\.functors\\.InvokerTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections4\\.functors\\.ChainedTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections4\\.functors\\.ConstantTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections4\\.functors\\.InstantiateTransformer$"), Pattern.compile("org\\.apache\\.commons\\.collections4\\.comparators\\.TransformingComparator$"), Pattern.compile("org\\.apache\\.commons\\.collections\\.functors\\.InvokerTransformer"), Pattern.compile("com\\.sun\\.org\\.apache\\.xalan\\.internal\\.xsltc\\.trax\\.TemplatesImpl$"), Pattern.compile("org\\.apache\\.commons\\.beanutils\\.BeanComparator$")};

    public SerialKiller(InputStream in) throws IOException {
        super(in);
    }

    public static Object deserialize(byte[] payload) throws IOException, ClassNotFoundException {
        if (payload == null || payload.length == 0 || payload.length > 1000000) {
            throw new IOException("payload");
        }
        try (SerialKiller in = new SerialKiller(new ByteArrayInputStream(payload));){
            Object object = in.readObject();
            return object;
        }
    }

    @Override
    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
        String name = desc.getName();
        for (Pattern pattern : BLACKLIST) {
            if (!pattern.matcher(name).find()) continue;
            throw new IOException("blocked " + name);
        }
        return super.resolveClass(desc);
    }
}

