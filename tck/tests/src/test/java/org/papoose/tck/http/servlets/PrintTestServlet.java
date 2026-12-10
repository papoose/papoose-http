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


/**
 * @version $Revision: $ $Date: $
 */
public class PrintTestServlet extends GenericServlet
{
    private String value = "done";

    public PrintTestServlet(String value)
    {
        this.value = value;
    }

    public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException
    {
        HttpServletResponse response = (HttpServletResponse) res;
        BufferedWriter stream = new BufferedWriter(new OutputStreamWriter(response.getOutputStream()));

        stream.write(value);
        stream.newLine();
        stream.close();

        response.setStatus(HttpServletResponse.SC_OK);
    }

    public String getServletInfo()
    {
        return PrintTestServlet.class.getName();
    }
}