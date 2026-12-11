// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;

import java.util.Collections;
import java.util.Dictionary;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

/**
 * The {@link HttpService} that one bundle uses. The proxy records the aliases that the bundle
 * registers. {@link #unregister()} removes all of these aliases.
 */
class HttpServiceProxy implements HttpService {
    private final Set<String> aliases = Collections.synchronizedSet(new HashSet<>());
    private final HttpServiceImpl service;

    HttpServiceProxy(HttpServiceImpl service) {
        this.service = service;
    }

    @SuppressWarnings("rawtypes")
    public void registerServlet(
            String alias, Servlet servlet, Dictionary initparams, HttpContext context)
            throws ServletException, NamespaceException {
        service.registerServlet(alias, servlet, initparams, context);
        aliases.add(alias);
    }

    public void registerResources(String alias, String name, HttpContext context)
            throws NamespaceException {
        service.registerResources(alias, name, context);
        aliases.add(alias);
    }

    public void unregister(String alias) {
        service.unregister(alias, true);
        aliases.remove(alias);
    }

    public HttpContext createDefaultHttpContext() {
        HttpContext context = service.createDefaultHttpContext();

        return context;
    }

    public void unregister() {
        for (String alias : aliases) {
            service.unregister(alias, false);
        }
        aliases.clear();
    }
}
