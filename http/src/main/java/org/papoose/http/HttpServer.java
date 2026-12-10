// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

/**
 * @version $Revision: $ $Date: $
 */
public interface HttpServer
{
    public final static String HTTP_MAX_THREAD_SIZE = "org.osgi.service.http.pool.size";
    public final static String HTTP_PORT = "org.osgi.service.http.port";
    public final static String HTTP_PORT_SECURE = "org.osgi.service.http.port.secure";
    public final static String HTTP_KEYSTORE = "org.papoose.service.http.keystore";
    public final static String HTTP_KEYSTORE_PASSWORD = "org.papoose.service.http.keystore.password";
    public final static String HTTP_TRUSTSTORE = "org.papoose.service.http.truststore";
    public final static String HTTP_TRUSTSTORE_PASSWORD = "org.papoose.service.http.truststore.password";
    public final static String HTTP_SERVER_PASSWORD = "org.papoose.service.http.server.password";

    ServletDispatcher getServletDispatcher();

    void start();

    void stop();
}
