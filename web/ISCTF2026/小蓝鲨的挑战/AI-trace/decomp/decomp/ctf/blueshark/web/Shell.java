/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.Lobby
 */
package ctf.blueshark.web;

import ctf.blueshark.Lobby;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public final class Shell {
    private static final Pattern LINE = Pattern.compile("[\\p{IsHan}A-Za-z0-9#._:/(),\\-]{1,80}");

    private Shell() {
    }

    public static String submit(String book, byte[] spoken) {
        if (spoken == null || spoken.length == 0 || spoken.length > 80) {
            return "the shell only carries one short line";
        }
        for (byte b : spoken) {
            if (b != 0 && b != 10 && b != 13) continue;
            return "the shell only carries one short line";
        }
        String text = new String(spoken, StandardCharsets.UTF_8);
        if (!LINE.matcher(text).matches()) {
            return "the shell only carries one short line";
        }
        return Lobby.offer((String)book, (String)text);
    }
}
