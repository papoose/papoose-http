// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http.servlets;

import javax.servlet.GenericServlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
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
public class AttributePrintTestServlet extends GenericServlet
{
    public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException
    {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        BufferedWriter stream = new BufferedWriter(new OutputStreamWriter(response.getOutputStream()));

        Enumeration<String> enumeration = getServletContext().getAttributeNames();
        SortedSet<String> names = new TreeSet<String>();
        while (enumeration.hasMoreElements())
        {
            names.add(enumeration.nextElement());
        }

        for (String name : names)
        {
            String value = (String) getServletContext().getAttribute(name);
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
        return AttributePrintTestServlet.class.getName();
    }
}