// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import org.osgi.service.http.HttpContext;

import java.util.Dictionary;

import javax.servlet.Servlet;

/** The registration of a servlet at an alias, with its servlet context and its init parameters. */
class ServletRegistration {
    private final String alias;
    private final Servlet servlet;
    private final ServletContextImpl context;
    private final Dictionary<?, ?> initParams;

    ServletRegistration(
            String alias,
            Servlet servlet,
            ServletContextImpl context,
            Dictionary<?, ?> initParams) {
        this.alias = ("/".equals(alias) ? "" : alias);
        this.servlet = servlet;
        this.context = context;
        this.initParams = initParams;
    }

    public ServletContextImpl getContext() {
        return context;
    }

    public HttpContext getHttpContext() {
        return context.getHttpContext();
    }

    public String getAlias() {
        return alias;
    }

    public Servlet getServlet() {
        return servlet;
    }

    public Dictionary<?, ?> getInitParams() {
        return initParams;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ServletRegistration that = (ServletRegistration) o;

        return alias.equals(that.alias);
    }

    @Override
    public int hashCode() {
        return alias.hashCode();
    }

    @Override
    public String toString() {
        return "ServletRegistration{" + "alias='" + alias + '\'' + '}';
    }
}
