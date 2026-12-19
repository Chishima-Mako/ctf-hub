/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Shelf {
    public static final String[] BOOKS = new String[]{"cc", "random", "reflect"};
    public static final String[] INSCRIPTIONS = new String[]{"FactoryTransformer#InstantiateFactory", "c3p0#PoolBackedDataSource", "IMPL_LOOKUP#staticFieldOffset"};
    private static final ConcurrentHashMap<String, Boolean> SEEN = new ConcurrentHashMap();

    private Shelf() {
    }

    public static synchronized String offer(String book, String text) {
        if (book == null || text == null) {
            return "empty";
        }
        int idx = Shelf.index(book);
        if (idx < 0) {
            return "unknown-book";
        }
        String trimmed = text.trim();
        if (!INSCRIPTIONS[idx].equals(trimmed)) {
            return "the shelf does not recognize this inscription";
        }
        SEEN.putIfAbsent(book, Boolean.TRUE);
        return Shelf.already();
    }

    private static String already() {
        if (!Shelf.open()) {
            StringBuilder missing = new StringBuilder("accepted. still dark:");
            for (String book : BOOKS) {
                if (Boolean.TRUE.equals(SEEN.get(book))) continue;
                missing.append(' ').append(book);
            }
            return missing.toString();
        }
        return "the hidden door is open";
    }

    public static boolean open() {
        for (String book : BOOKS) {
            if (Boolean.TRUE.equals(SEEN.get(book))) continue;
            return false;
        }
        return true;
    }

    public static String flag() {
        if (!Shelf.open()) {
            return "";
        }
        try {
            String path = System.getenv("FLAG");
            return Files.readString(Path.of(path == null || path.isBlank() ? "/flag" : path, new String[0]), StandardCharsets.UTF_8).trim();
        }
        catch (IOException e) {
            return "";
        }
    }

    public static Map<String, Boolean> progress() {
        LinkedHashMap<String, Boolean> out = new LinkedHashMap<String, Boolean>();
        for (String book : BOOKS) {
            out.put(book, Boolean.TRUE.equals(SEEN.get(book)));
        }
        return out;
    }

    private static int index(String book) {
        for (int i = 0; i < BOOKS.length; ++i) {
            if (!BOOKS[i].equals(book)) continue;
            return i;
        }
        return -1;
    }
}

