// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.logging.Logger;


/**
 * @version $Revision: $ $Date: $
 */
public class RequestWrapper extends HttpServletRequestWrapper
{
    private final static String CLASS_NAME = RequestWrapper.class.getName();
    private final static Logger LOGGER = Logger.getLogger(CLASS_NAME);
    private final String alias;

    /**
     * Constructs a request object wrapping the given request.
     *
     * @throws IllegalArgumentException if the request is null
     */
    public RequestWrapper(String alias, HttpServletRequest request)
    {
        super(request);
        this.alias = alias;
    }

    @Override
    public String getPathInfo()
    {
        return super.getPathInfo().substring(alias.length());
    }

    @Override
    public String getServletPath()
    {
        return alias;
    }
}
