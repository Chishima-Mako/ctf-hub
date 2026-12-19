/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.book.KleeBook$Servlet
 *  jakarta.servlet.Servlet
 *  org.eclipse.jetty.server.Handler
 *  org.eclipse.jetty.server.Server
 *  org.eclipse.jetty.servlet.ServletContextHandler
 *  org.eclipse.jetty.servlet.ServletHolder
 */
package ctf.blueshark.book;

import ctf.blueshark.book.KleeBook;
import java.util.Map;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class KleeBook {
    public static final String INSCRIPTION = "c3p0#PoolBackedDataSource";

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8082"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.addServlet(new ServletHolder((jakarta.servlet.Servlet)new Servlet()), "/");
        server.setHandler((Handler)context);
        server.start();
        System.out.println("blue-shark-klee listening on " + port);
        server.join();
    }

    static String nested(Object back) {
        try {
            Object value = ((Map)back.getClass().getMethod("getUserOverrides", new Class[0]).invoke(back, new Object[0])).get("word");
            return value instanceof String ? (String)value : null;
        }
        catch (Throwable ignored) {
            return null;
        }
    }
}
