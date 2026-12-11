// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import org.osgi.service.http.HttpContext;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.security.AccessControlContext;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.Properties;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * A servlet that sends resources from an {@link HttpContext}. The resource name is the registered
 * name followed by the path info of the request.
 */
class ResourceServletWrapper extends HttpServlet {
    private final String alias;
    private final String name;
    private final HttpContext httpContext;
    private final AccessControlContext acc;
    private final Properties mime;

    ResourceServletWrapper(
            String alias,
            String name,
            HttpContext httpContext,
            AccessControlContext acc,
            Properties mime) {
        this.alias = alias;
        this.name = name;
        this.httpContext = httpContext;
        this.acc = acc;
        this.mime = mime;
    }

    @Override
    protected void service(final HttpServletRequest req, final HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        path = name + path;

        final URL url = httpContext.getResource(path);

        if (url == null) {
            throw new ResourceNotFoundException();
        }

        String contentType = httpContext.getMimeType(path);
        if (contentType == null) {
            int index = path.lastIndexOf(".");
            if (index > 0) {
                contentType = mime.getProperty(path.substring(index + 1));
            }
        }
        if (contentType != null) {
            resp.setContentType(contentType);
        }

        try {
            if (System.getSecurityManager() == null) {
                generateResponse(url, resp, req);
            } else {
                AccessController.doPrivileged(
                        (PrivilegedExceptionAction<Void>)
                                () -> {
                                    generateResponse(url, resp, req);

                                    return null;
                                },
                        acc);
            }
        } catch (PrivilegedActionException pae) {
            Exception exception = pae.getException();
            if (exception instanceof ServletException) {
                throw (ServletException) exception;
            }
            if (exception instanceof IOException) {
                throw (IOException) exception;
            }

            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } catch (IOException ioe) {
            throw ioe;
        } catch (RuntimeException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void generateResponse(URL url, HttpServletResponse resp, HttpServletRequest req)
            throws IOException {
        URLConnection conn = url.openConnection();

        long lastModified = conn.getLastModified();
        if (lastModified != 0) {
            resp.setDateHeader("Last-Modified", lastModified);
        }

        long modifiedSince = req.getDateHeader("If-Modified-Since");
        if (lastModified == 0 || modifiedSince == -1 || lastModified > modifiedSince) {
            resp.setContentLength(copyResource(conn.getInputStream(), resp.getOutputStream()));
            resp.setStatus(HttpServletResponse.SC_OK);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
        }
    }

    static int copyResource(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[4096];
        int length = 0;
        int n;

        try (InputStream input = in;
                OutputStream output = out) {
            while ((n = input.read(buf, 0, buf.length)) != -1) {
                output.write(buf, 0, n);
                length += n;
            }

            return length;
        }
    }
}
