// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http.servlets;

import javax.servlet.GenericServlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Enumeration;
import java.util.SortedSet;
import java.util.TreeSet;


/**
 * @version $Revision: $ $Date: $
 */
public class ServletContextInitParameterTestServlet extends GenericServlet
{
    public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException
    {
        HttpServletResponse response = (HttpServletResponse) res;
        BufferedWriter stream = new BufferedWriter(new OutputStreamWriter(response.getOutputStream()));

        Enumeration<String> enumeration = getServletConfig().getServletContext().getInitParameterNames();
        SortedSet<String> names = new TreeSet<String>();
        while (enumeration.hasMoreElements())
        {
            names.add(enumeration.nextElement());
        }

        for (String name : names)
        {
            String value = getServletConfig().getServletContext().getInitParameter(name);
            stream.write("#");
            stream.write(name);
            stream.write(":");
            stream.write(value);
        }
        stream.write("#");
        stream.newLine();
        stream.close();

        response.setStatus(HttpServletResponse.SC_OK);
    }

    public String getServletInfo()
    {
        return ServletContextInitParameterTestServlet.class.getName();
    }
}