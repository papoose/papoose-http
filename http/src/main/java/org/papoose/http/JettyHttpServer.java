// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import org.mortbay.jetty.Server;
import org.mortbay.jetty.nio.SelectChannelConnector;
import org.mortbay.jetty.security.SslSocketConnector;
import org.mortbay.jetty.servlet.Context;
import org.mortbay.jetty.servlet.ServletHolder;
import org.mortbay.thread.QueuedThreadPool;
import org.papoose.http.util.Util;

import java.util.Dictionary;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * An {@link HttpServer} that uses Jetty. If Jetty cannot start or stop, {@link #start()} and {@link
 * #stop()} log a warning and do not throw an exception.
 */
public class JettyHttpServer implements HttpServer {
    private static final String CLASS_NAME = JettyHttpServer.class.getName();
    private static final Logger LOGGER = Logger.getLogger(CLASS_NAME);
    private final Server server = new Server();
    private final ServletDispatcher servletDispatcher = new ServletDispatcher();

    public ServletDispatcher getServletDispatcher() {
        return servletDispatcher;
    }

    @Override
    public void start() {
        try {
            server.start();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error starting container", e);
        }
    }

    @Override
    public void stop() {
        try {
            server.stop();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error stopping container", e);
        }
    }

    /**
     * Creates a Jetty server from configuration properties. This method does not start the server.
     *
     * <p>The server has an HTTP connector only if {@link HttpServer#HTTP_PORT} has a value. The
     * server has an HTTPS connector only if {@link HttpServer#HTTP_PORT_SECURE} has a value. The
     * default maximum number of threads is 5.
     *
     * @param dictionary the configuration properties, with the names in {@link HttpServer}
     * @return the new server
     */
    public static HttpServer generate(Dictionary<?, ?> dictionary) {
        JettyHttpServer server = new JettyHttpServer(dictionary);

        return server;
    }

    private JettyHttpServer(Dictionary<?, ?> properties) {
        int maxThreads = Util.parseInt(properties.get(HTTP_MAX_THREAD_SIZE), 5);

        if (LOGGER.isLoggable(Level.CONFIG)) {
            LOGGER.config("Max threads: " + maxThreads);
        }

        server.setThreadPool(new QueuedThreadPool(maxThreads));

        Context root = new Context(server, "/", Context.SESSIONS);

        root.addServlet(new ServletHolder(servletDispatcher), "/*");

        int port = Util.parseInt(properties.get(HTTP_PORT), -1);
        int securePort = Util.parseInt(properties.get(HTTP_PORT_SECURE), -1);

        if (port != -1) {
            if (LOGGER.isLoggable(Level.CONFIG)) {
                LOGGER.config("port: " + port);
            }

            SelectChannelConnector connector = new SelectChannelConnector();

            connector.setPort(port);

            server.addConnector(connector);
        }

        if (securePort != -1) {
            if (LOGGER.isLoggable(Level.CONFIG)) {
                LOGGER.config("securePort: " + securePort);
            }

            SslSocketConnector sslConnector = new SslSocketConnector();

            if (properties.get(HTTP_KEYSTORE) != null) {
                sslConnector.setKeystore((String) properties.get(HTTP_KEYSTORE));
            }
            if (properties.get(HTTP_TRUSTSTORE) != null) {
                sslConnector.setTruststore((String) properties.get(HTTP_TRUSTSTORE));
            }
            if (properties.get(HTTP_KEYSTORE_PASSWORD) != null) {
                sslConnector.setPassword((String) properties.get(HTTP_KEYSTORE_PASSWORD));
            }
            if (properties.get(HTTP_TRUSTSTORE_PASSWORD) != null) {
                sslConnector.setTrustPassword((String) properties.get(HTTP_TRUSTSTORE_PASSWORD));
            }
            if (properties.get(HTTP_SERVER_PASSWORD) != null) {
                sslConnector.setKeyPassword((String) properties.get(HTTP_SERVER_PASSWORD));
            }

            sslConnector.setMaxIdleTime(30000);
            sslConnector.setPort(securePort);

            server.addConnector(sslConnector);
        }
    }
}
