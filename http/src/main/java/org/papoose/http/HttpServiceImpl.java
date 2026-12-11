// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceFactory;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;

import java.io.IOException;
import java.net.URL;
import java.security.AccessController;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * A service factory that gives each bundle an OSGi {@link HttpService}.
 *
 * <p>Each bundle registers servlets and resources at aliases in one {@link ServletDispatcher}. When
 * a bundle releases its service, the factory unregisters the aliases of that bundle.
 */
public class HttpServiceImpl implements ServiceFactory {
    private static final String CLASS_NAME = HttpServiceImpl.class.getName();
    private static final Logger LOGGER = Logger.getLogger(CLASS_NAME);
    private static final Properties EMPTY_PARAMS = new Properties();
    private final Object lock = new Object();
    private final Properties mime;
    private final Map<HttpContext, ServletContextImpl> contexts = new HashMap<>();
    private static final Set<Servlet> SERVLETS = new HashSet<>();
    private final Map<String, ServletRegistration> registrations = new HashMap<>();
    private final BundleContext context;
    private final ServletDispatcher dispatcher;

    /**
     * Creates a factory. Reads the default MIME types from {@code mime.properties}.
     *
     * @param context the bundle context that supplies the default resources
     * @param dispatcher the dispatcher that receives the servlet registrations
     * @throws IllegalArgumentException if an argument is {@code null}
     */
    public HttpServiceImpl(BundleContext context, ServletDispatcher dispatcher) {
        if (context == null) {
            throw new IllegalArgumentException("Bundle context is null");
        }
        if (dispatcher == null) {
            throw new IllegalArgumentException("Servlet dispatcher is null");
        }

        this.context = context;
        this.dispatcher = dispatcher;
        this.mime = new Properties();

        try {
            this.mime.load(
                    HttpServiceImpl.class.getClassLoader().getResourceAsStream("mime.properties"));
        } catch (IOException ioe) {
            LOGGER.log(Level.WARNING, "Unable to load default MIME mapping", ioe);
        }
    }

    /** Start the HTTP service */
    public void start() {}

    /**
     * Stop the HTTP service.
     *
     * <p>This method assumes that the service registration has been removed.
     */
    public void stop() {
        dispatcher.clear();
        contexts.clear();
        registrations.clear();
    }

    /** {@inheritDoc} */
    void registerServlet(
            String alias, Servlet servlet, Dictionary<?, ?> initParams, HttpContext httpContext)
            throws ServletException, NamespaceException {
        if (servlet == null) {
            throw new IllegalArgumentException("Servlet cannot be null");
        }

        Properties p;
        if (initParams == null) {
            p = EMPTY_PARAMS;
        } else {
            p = new Properties();

            Enumeration<?> enumeration = initParams.keys();
            while (enumeration.hasMoreElements()) {
                Object key = enumeration.nextElement();
                p.put(key, initParams.get(key));
            }
        }

        ServletRegistration registration;
        ServletContextImpl servletContext;
        synchronized (lock) {
            if (SERVLETS.contains(servlet)) {
                throw new ServletException("Unique instances are required for each registration");
            }

            SERVLETS.add(servlet);

            if (registrations.containsKey(alias)) {
                throw new NamespaceException("Alias " + alias + " already registered");
            }

            if (httpContext == null) {
                httpContext = createDefaultHttpContext();
            }

            servletContext = contexts.get(httpContext);
            if (servletContext == null) {
                contexts.put(
                        httpContext,
                        servletContext = new ServletContextImpl(httpContext, dispatcher));
            }

            registration = new ServletRegistration(alias, servlet, servletContext, p);
            registrations.put(alias, registration);

            servletContext.incrementReferenceCount();
        }

        try {
            ServletContextImpl.insertCurrentServlet(registration);

            servlet.init(new ServletConfigImpl(alias, servletContext, p));

            dispatcher.register(registration);
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "Error initializing servlet", t);

            synchronized (lock) {
                servletContext = contexts.get(httpContext);
                servletContext.decrementReferenceCount();
                if (servletContext.getReferenceCount() == 0) {
                    contexts.remove(registration.getHttpContext());
                }

                SERVLETS.remove(servlet);

                registrations.remove(alias);
            }

            LOGGER.throwing(CLASS_NAME, "registerServlet", t);

            if (t instanceof ServletException) {
                throw (ServletException) t;
            }
            throw (RuntimeException) t;
        } finally {
            ServletContextImpl.insertCurrentServlet(null);
        }
    }

    /** {@inheritDoc} */
    void registerResources(String alias, String name, HttpContext httpContext)
            throws NamespaceException {
        if (httpContext == null) {
            httpContext = createDefaultHttpContext();
        }

        try {
            registerServlet(
                    alias,
                    new ResourceServletWrapper(
                            alias, name, httpContext, AccessController.getContext(), mime),
                    EMPTY_PARAMS,
                    httpContext);
        } catch (ServletException se) {
            LOGGER.log(Level.SEVERE, "Error registering resource wrapper servlet", se);
        }
    }

    /** {@inheritDoc} */
    void unregister(String alias, boolean destroy) {
        ServletRegistration registration;
        synchronized (lock) {
            registration = registrations.remove(alias);

            if (registration == null) {
                return;
            }

            ServletContextImpl servletContext = registration.getContext();

            servletContext.decrementReferenceCount();
            if (servletContext.getReferenceCount() == 0) {
                contexts.remove(registration.getHttpContext());
            }

            SERVLETS.remove(registration.getServlet());
        }

        try {
            dispatcher.unregister(registration);

            if (destroy) {
                registration.getServlet().destroy();
            }
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "Error destroying servlet", t);
        }
    }

    /** {@inheritDoc} */
    HttpContext createDefaultHttpContext() {
        HttpContext defaultContext =
                new HttpContext() {
                    public boolean handleSecurity(
                            HttpServletRequest request, HttpServletResponse response)
                            throws IOException {
                        return true;
                    }

                    public URL getResource(String name) {
                        if (name.startsWith("/")) {
                            name = name.substring(1);
                        }

                        return context.getBundle().getResource(name);
                    }

                    public String getMimeType(String name) {
                        return null;
                    }
                };

        return defaultContext;
    }

    @Override
    public Object getService(Bundle bundle, ServiceRegistration registration) {
        return new HttpServiceProxy(this);
    }

    @Override
    public void ungetService(Bundle bundle, ServiceRegistration registration, Object service) {
        ((HttpServiceProxy) service).unregister();
    }
}
