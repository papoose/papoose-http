// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * A servlet that sends each request to the registered servlet with the best alias for the request
 * path.
 *
 * <p>The dispatcher compares the full path with each alias first. If no alias is equal to the path,
 * the dispatcher removes the last path segment and tries again. If no alias matches, the dispatcher
 * sends a 404 (Not Found) error.
 */
public class ServletDispatcher extends HttpServlet {
    private static final String CLASS_NAME = ServletDispatcher.class.getName();
    private static final Logger LOGGER = Logger.getLogger(CLASS_NAME);

    /** The servlet registrations that this dispatcher searches for each request. */
    private final List<ServletRegistration> registrations = new CopyOnWriteArrayList<>();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();

        while (true) {
            for (ServletRegistration registration : registrations) {
                if (path.equals(registration.getAlias())) {
                    if (registration.getHttpContext().handleSecurity(req, resp)) {
                        ServletContextImpl.insertCurrentServlet(registration);

                        try {
                            registration
                                    .getServlet()
                                    .service(
                                            new RequestWrapper(registration.getAlias(), req), resp);
                            return;
                        } catch (ServletException e) {
                            throw e;
                        } catch (IOException e) {
                            throw e;
                        } catch (ResourceNotFoundException e) {
                            if (LOGGER.isLoggable(Level.FINEST)) {
                                LOGGER.finest(
                                        "Registration at "
                                                + registration.getAlias()
                                                + " has no resource");
                            }
                        } catch (Throwable t) {
                            LOGGER.log(Level.WARNING, "Problems calling ", t);
                            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                            return;
                        } finally {
                            ServletContextImpl.insertCurrentServlet(null);
                        }
                    } else {
                        return;
                    }
                }
            }

            path = path.substring(0, Math.max(0, path.length() - 1));
            int index = path.lastIndexOf('/');
            if (index == -1) {
                break;
            }
            path = path.substring(0, index);
        }

        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    void register(ServletRegistration registration) {
        registrations.add(registration);
    }

    void unregister(ServletRegistration registration) {
        registrations.remove(registration);
    }

    void clear() {
        registrations.clear();
    }

    /**
     * Returns the servlet context of the registered servlet with the best alias for a path. The
     * match is the same as the match for a request.
     *
     * @param uripath the path to match
     * @return the servlet context, or {@code null} if no alias matches
     */
    public ServletContext getContext(String uripath) {
        while (true) {
            for (ServletRegistration registration : registrations) {
                if (uripath.equals(registration.getAlias())) {
                    ServletContext context = registration.getContext();

                    return context;
                }
            }

            uripath = uripath.substring(0, Math.max(0, uripath.length() - 1));
            int index = uripath.lastIndexOf('/');
            if (index == -1) {
                break;
            }
            uripath = uripath.substring(0, index);
        }

        return null;
    }

    RequestDispatcher getRequestDispatcher(String path) {
        while (true) {
            for (final ServletRegistration registration : registrations) {
                if (path.equals(registration.getAlias())) {
                    RequestDispatcher dispatcher =
                            new RequestDispatcher() {
                                public void forward(
                                        ServletRequest request, ServletResponse response)
                                        throws ServletException, IOException {
                                    HttpServletRequest req = (HttpServletRequest) request;
                                    HttpServletResponse resp = (HttpServletResponse) response;

                                    if (registration.getHttpContext().handleSecurity(req, resp)) {
                                        ServletContextImpl.insertCurrentServlet(registration);

                                        try {
                                            registration
                                                    .getServlet()
                                                    .service(
                                                            new RequestWrapper(
                                                                    registration.getAlias(), req),
                                                            resp);
                                        } catch (ServletException e) {
                                            throw e;
                                        } catch (IOException e) {
                                            throw e;
                                        } catch (ResourceNotFoundException e) {
                                            if (LOGGER.isLoggable(Level.FINEST)) {
                                                LOGGER.finest(
                                                        "Registration at "
                                                                + registration.getAlias()
                                                                + " has no resource");
                                            }
                                        } catch (Throwable t) {
                                            LOGGER.log(Level.WARNING, "Problems calling ", t);
                                            resp.sendError(
                                                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                                        } finally {
                                            ServletContextImpl.insertCurrentServlet(null);
                                        }
                                    }
                                }

                                public void include(
                                        ServletRequest request, ServletResponse response)
                                        throws ServletException, IOException {
                                    HttpServletRequest req = (HttpServletRequest) request;
                                    HttpServletResponse resp = (HttpServletResponse) response;

                                    if (registration.getHttpContext().handleSecurity(req, resp)) {
                                        ServletContextImpl.insertCurrentServlet(registration);

                                        try {
                                            registration
                                                    .getServlet()
                                                    .service(
                                                            new RequestWrapper(
                                                                    registration.getAlias(), req),
                                                            resp);
                                        } catch (ServletException e) {
                                            throw e;
                                        } catch (IOException e) {
                                            throw e;
                                        } catch (ResourceNotFoundException e) {
                                            if (LOGGER.isLoggable(Level.FINEST)) {
                                                LOGGER.finest(
                                                        "Registration at "
                                                                + registration.getAlias()
                                                                + " has no resource");
                                            }
                                        } catch (Throwable t) {
                                            LOGGER.log(Level.WARNING, "Problems calling ", t);
                                            resp.sendError(
                                                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                                        } finally {
                                            ServletContextImpl.insertCurrentServlet(null);
                                        }
                                    }
                                }

                                @Override
                                public String toString() {
                                    return "RequestDispatcher{" + "r=" + registration + '}';
                                }
                            };

                    return dispatcher;
                }
            }

            path = path.substring(0, Math.max(0, path.length() - 1));
            int index = path.lastIndexOf('/');
            if (index == -1) {
                break;
            }
            path = path.substring(0, index);
        }

        return null;
    }

    RequestDispatcher getNamedDispatcher(String name) {
        RequestDispatcher dispatcher = getRequestDispatcher(name);

        return dispatcher;
    }
}
