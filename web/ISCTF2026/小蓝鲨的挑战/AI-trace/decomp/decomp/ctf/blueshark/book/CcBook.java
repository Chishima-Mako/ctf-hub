/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ctf.blueshark.book.CcBook$Servlet
 *  jakarta.servlet.Servlet
 *  org.eclipse.jetty.server.Handler
 *  org.eclipse.jetty.server.Server
 *  org.eclipse.jetty.servlet.ServletContextHandler
 *  org.eclipse.jetty.servlet.ServletHolder
 */
package ctf.blueshark.book;

import ctf.blueshark.book.CcBook;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public final class CcBook {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(0);
        context.addServlet(new ServletHolder((jakarta.servlet.Servlet)new Servlet()), "/");
        server.setHandler((Handler)context);
        server.start();
        System.out.println("blue-shark-cc listening on " + port);
        server.join();
    }
}
