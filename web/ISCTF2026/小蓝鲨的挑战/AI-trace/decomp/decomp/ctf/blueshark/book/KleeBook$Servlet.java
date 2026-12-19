/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.web.Pages
 *  ctf.blueshark.web.Shell
 *  jakarta.servlet.http.HttpServlet
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 */
package ctf.blueshark.book;

import ctf.blueshark.book.KleeBook;
import ctf.blueshark.web.Pages;
import ctf.blueshark.web.Shell;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public static final class KleeBook.Servlet
extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=utf-8");
        resp.getWriter().write(Pages.bookPage((String)"random", (String)"\u53ef\u8389\u70b8\u5f39\uff01\uff01\uff01", (String)"\u53ef\u8389\u7684\u70b8\u5f39\u4f1a\u7ed9\u4f60\u627e\u5230\u901a\u5173\u51fa\u53e3\u7684\u3002\u8fd9\u672c\u4e66\u53ea\u6536 base64\uff0c\u4ee5 rO0 \u5f00\u5934\u3002", (String)"/", (String)Pages.ccForm()));
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Object back;
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(KleeBook.Servlet.body(req)));){
                back = in.readObject();
            }
            if (KleeBook.INSCRIPTION.equals(KleeBook.nested(back))) {
                Shell.submit((String)"random", (byte[])KleeBook.INSCRIPTION.getBytes(StandardCharsets.UTF_8));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        resp.setStatus(303);
        resp.setHeader("Location", "/");
    }

    private static byte[] body(HttpServletRequest req) throws IOException {
        String text = req.getParameter("b64");
        if (text == null) {
            text = new String(req.getInputStream().readNBytes(1000000), StandardCharsets.US_ASCII);
        }
        if (!(text = text.replaceAll("\\s", "")).startsWith("rO0")) {
            throw new IllegalArgumentException("want base64");
        }
        return Base64.getMimeDecoder().decode(text);
    }
}
