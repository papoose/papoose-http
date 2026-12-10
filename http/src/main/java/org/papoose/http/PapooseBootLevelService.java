// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.osgi.framework.BundleContext;
import org.osgi.service.http.HttpService;

import org.papoose.core.Papoose;


/**
 * Starts and stops the HTTP service of a Papoose framework.
 */
public class PapooseBootLevelService
{
    private final static String CLASS_NAME = PapooseBootLevelService.class.getName();
    private final static Logger LOGGER = Logger.getLogger(CLASS_NAME);
    private volatile HttpServer server;
    private volatile HttpServiceImpl httpService;

    /**
     * Creates a Jetty server from the framework properties and starts it. Registers an
     * {@link HttpService} for the server in the system bundle context. If the service
     * is already started, this method logs a warning and does nothing.
     *
     * @param papoose the framework that supplies the properties and the system bundle context
     * @throws IllegalArgumentException if {@code papoose} is {@code null}
     */
    public void start(Papoose papoose)
    {
        if (papoose == null) throw new IllegalArgumentException("Papoose instance is null");

        if (server != null)
        {
            LOGGER.log(Level.WARNING, "Http service already started");
            return;
        }

        LOGGER.finest("Provisioning Jetty server");
        server = JettyHttpServer.generate(papoose.getProperties());

        server.start();

        BundleContext bundleContext = papoose.getSystemBundleContext();

        httpService = new HttpServiceImpl(bundleContext, server.getServletDispatcher());

        httpService.start();
        bundleContext.registerService(HttpService.class.getName(), httpService, null);
    }

    /**
     * Stop the boot level service.
     *
     * Boot level services are stopped when the Papoose framework is being
     * stopped. There's no point in unregistering the service since all other
     * bundles have been uninstalled.
     */
    public void stop()
    {
        if (server == null)
        {
            LOGGER.log(Level.WARNING, "Http service already stopped");
            return;
        }

        httpService.stop();
        httpService = null;
        server.stop();
        server = null;
    }
}
