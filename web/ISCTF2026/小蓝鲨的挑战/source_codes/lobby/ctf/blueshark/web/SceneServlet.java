/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;

public final class SceneServlet
extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String uri = req.getRequestURI();
        String name = uri.substring(uri.lastIndexOf(47) + 1);
        if (!"study.svg".equals(name) && !"chamber.svg".equals(name)) {
            resp.sendError(404);
            return;
        }
        try (InputStream in = SceneServlet.class.getResourceAsStream("/static/" + name);){
            if (in == null) {
                resp.sendError(404);
                return;
            }
            resp.setContentType("image/svg+xml");
            in.transferTo(resp.getOutputStream());
        }
    }
}

