// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import java.util.Enumeration;
import java.util.Properties;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;

/** The servlet configuration of a registered servlet. The servlet name is the alias. */
class ServletConfigImpl implements ServletConfig {
    private final String alias;
    private final ServletContextImpl servletContext;
    private final Properties initParams;

    ServletConfigImpl(String alias, ServletContextImpl servletContext, Properties initParams) {
        this.alias = alias;
        this.servletContext = servletContext;
        this.initParams = initParams;
    }

    public String getServletName() {
        return alias;
    }

    public ServletContext getServletContext() {
        return servletContext;
    }

    public String getInitParameter(String name) {
        return (String) initParams.get(name);
    }

    @SuppressWarnings("rawtypes")
    public Enumeration getInitParameterNames() {
        return initParams.keys();
    }
}
