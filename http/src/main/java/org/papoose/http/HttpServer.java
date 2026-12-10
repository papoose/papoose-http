// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

/**
 * An HTTP server that sends each request to one {@link ServletDispatcher}.
 *
 * <p>The constants in this interface are the names of configuration properties.
 */
public interface HttpServer
{
    /**
     * The maximum number of threads in the thread pool of the server.
     */
    public final static String HTTP_MAX_THREAD_SIZE = "org.osgi.service.http.pool.size";
    /**
     * The port of the HTTP connector.
     */
    public final static String HTTP_PORT = "org.osgi.service.http.port";
    /**
     * The port of the HTTPS connector.
     */
    public final static String HTTP_PORT_SECURE = "org.osgi.service.http.port.secure";
    /**
     * The location of the key store for HTTPS.
     */
    public final static String HTTP_KEYSTORE = "org.papoose.service.http.keystore";
    /**
     * The password of the key store.
     */
    public final static String HTTP_KEYSTORE_PASSWORD = "org.papoose.service.http.keystore.password";
    /**
     * The location of the trust store for HTTPS.
     */
    public final static String HTTP_TRUSTSTORE = "org.papoose.service.http.truststore";
    /**
     * The password of the trust store.
     */
    public final static String HTTP_TRUSTSTORE_PASSWORD = "org.papoose.service.http.truststore.password";
    /**
     * The password of the server key in the key store.
     */
    public final static String HTTP_SERVER_PASSWORD = "org.papoose.service.http.server.password";

    /**
     * Returns the dispatcher that receives each request to this server.
     *
     * @return the dispatcher of this server
     */
    ServletDispatcher getServletDispatcher();

    /**
     * Starts the server.
     */
    void start();

    /**
     * Stops the server.
     */
    void stop();
}
