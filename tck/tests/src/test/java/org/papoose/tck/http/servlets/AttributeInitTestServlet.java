// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http.servlets;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;

import javax.servlet.GenericServlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/** */
public class AttributeInitTestServlet extends GenericServlet {
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        getServletContext().setAttribute("a", "1");
        getServletContext().setAttribute("b", "2");
        getServletContext().setAttribute("c", "3");
    }

    public void service(ServletRequest req, ServletResponse res)
            throws ServletException, IOException {
        HttpServletResponse response = (HttpServletResponse) res;
        BufferedWriter stream =
                new BufferedWriter(new OutputStreamWriter(response.getOutputStream()));

        stream.write("done");
        stream.newLine();
        stream.close();

        response.setStatus(HttpServletResponse.SC_OK);
    }

    public String getServletInfo() {
        return AttributeInitTestServlet.class.getName();
    }
}
