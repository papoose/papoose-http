// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.bundles.servlet;

import org.papoose.test.bundles.share.Share;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

import javax.servlet.GenericServlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/**
 * A servlet that records its lifecycle in the {@link Share} service. The servlet puts {@code INIT}
 * on init, {@code HIT} on each request, and {@code DESTROY} on destroy. Each response holds the
 * text {@code HIT}.
 */
public class TestServlet extends GenericServlet {
    private final Share share;

    /**
     * Creates a test servlet.
     *
     * @param share the service that receives the records
     */
    public TestServlet(Share share) {
        this.share = share;
    }

    @Override
    public void service(ServletRequest req, ServletResponse res)
            throws ServletException, IOException {
        share.put("HIT", Boolean.TRUE);

        HttpServletResponse response = (HttpServletResponse) res;
        BufferedWriter stream =
                new BufferedWriter(
                        new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));

        stream.write("HIT");
        stream.newLine();
        stream.close();

        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    public void init() throws ServletException {
        share.put("INIT", true);
    }

    @Override
    public void destroy() {
        share.put("DESTROY", true);
    }
}
