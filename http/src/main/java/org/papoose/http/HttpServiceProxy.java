// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.util.Collections;
import java.util.Dictionary;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;


/**
 * @version $Revision: $ $Date: $
 */
class HttpServiceProxy implements HttpService
{
    private final static String CLASS_NAME = HttpServiceProxy.class.getName();
    private final static Logger LOGGER = Logger.getLogger(CLASS_NAME);
    private final Set<String> aliases = Collections.synchronizedSet(new HashSet<String>());
    private final HttpServiceImpl service;

    HttpServiceProxy(HttpServiceImpl service)
    {
        this.service = service;
    }

    @SuppressWarnings("rawtypes")
    public void registerServlet(String alias, Servlet servlet, Dictionary initparams, HttpContext context) throws ServletException, NamespaceException
    {
        LOGGER.entering(CLASS_NAME, "registerServlet", new Object[]{ alias, servlet, initparams, context });

        service.registerServlet(alias, servlet, initparams, context);
        aliases.add(alias);

        LOGGER.exiting(CLASS_NAME, "registerServlet");
    }

    public void registerResources(String alias, String name, HttpContext context) throws NamespaceException
    {
        LOGGER.entering(CLASS_NAME, "registerResources", new Object[]{ alias, name, context });

        service.registerResources(alias, name, context);
        aliases.add(alias);

        LOGGER.exiting(CLASS_NAME, "registerResources");
    }

    public void unregister(String alias)
    {
        LOGGER.entering(CLASS_NAME, "unregister", alias);

        service.unregister(alias, true);
        aliases.remove(alias);

        LOGGER.exiting(CLASS_NAME, "unregister");
    }

    public HttpContext createDefaultHttpContext()
    {
        LOGGER.entering(CLASS_NAME, "createDefaultHttpContext");

        HttpContext context = service.createDefaultHttpContext();

        LOGGER.exiting(CLASS_NAME, "createDefaultHttpContext", context);

        return context;
    }

    public void unregister()
    {
        LOGGER.entering(CLASS_NAME, "unregister");

        for (String alias : aliases)
        {
            service.unregister(alias, false);
        }
        aliases.clear();

        LOGGER.exiting(CLASS_NAME, "unregister");
    }
}
