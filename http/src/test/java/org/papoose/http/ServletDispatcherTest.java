// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.osgi.service.http.HttpContext;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** */
public class ServletDispatcherTest {
    @Test
    public void testNoRegistrants() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();

        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.service(request, response);

        verify(response, only()).sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    public void testOneRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/a/b", servlet, sc, null);

        doAnswer(
                        invocation -> {
                            HttpServletResponse resp =
                                    (HttpServletResponse) invocation.getArguments()[1];
                            resp.setStatus(HttpServletResponse.SC_OK);
                            return null;
                        })
                .when(servlet)
                .service((ServletRequest) any(), (ServletResponse) any());
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, only()).handleSecurity(request, response);
        verify(response, only()).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    public void testFailedSecurityCheck() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/a/b", servlet, sc, null);

        when(context.handleSecurity(request, response))
                .thenAnswer(
                        invocation -> {
                            HttpServletResponse resp =
                                    (HttpServletResponse) invocation.getArguments()[1];
                            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            return false;
                        });
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, only()).handleSecurity(request, response);
        verify(response, only()).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    public void testSimplePathRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/", servlet, sc, null);

        doAnswer(
                        invocation -> {
                            HttpServletResponse resp =
                                    (HttpServletResponse) invocation.getArguments()[1];
                            resp.setStatus(HttpServletResponse.SC_OK);
                            return null;
                        })
                .when(servlet)
                .service((ServletRequest) any(), (ServletResponse) any());
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, only()).handleSecurity(request, response);
        verify(response, only()).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    public void testNaughtyRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/a/b", servlet, sc, null);

        doThrow(new NullPointerException())
                .when(servlet)
                .service((ServletRequest) any(), (ServletResponse) any());
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, only()).handleSecurity(request, response);
        verify(response, only()).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }

    @Test
    public void testStumblingRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/a/b", servlet, sc, null);

        doThrow(new ServletException())
                .when(servlet)
                .service((ServletRequest) any(), (ServletResponse) any());
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        try {
            dispatcher.service(request, response);
            fail("Should have passed on the exception");
        } catch (ServletException ignore) {
        }

        verify(context, only()).handleSecurity(request, response);
        verify(response, never()).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }

    @Test
    public void testWrongPathRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/cad", servlet, sc, null);

        doAnswer(
                        invocation -> {
                            HttpServletResponse resp =
                                    (HttpServletResponse) invocation.getArguments()[1];
                            resp.setStatus(HttpServletResponse.SC_OK);
                            return null;
                        })
                .when(servlet)
                .service(request, response);
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/b/c");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, never()).handleSecurity(request, response);
        verify(response, only()).sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    public void testMatchingRegistrant() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletDispatcher dispatcher = new ServletDispatcher();
        Servlet servlet = mock(Servlet.class);
        HttpContext context = mock(HttpContext.class);
        ServletContextImpl sc = new ServletContextImpl(context, null);
        ServletRegistration registration = new ServletRegistration("/a/b", servlet, sc, null);

        doAnswer(
                        invocation -> {
                            HttpServletResponse resp =
                                    (HttpServletResponse) invocation.getArguments()[1];
                            resp.setStatus(HttpServletResponse.SC_OK);
                            return null;
                        })
                .when(servlet)
                .service(request, response);
        when(context.handleSecurity(request, response)).thenReturn(true);
        when(request.getPathInfo()).thenReturn("/a/bar");

        dispatcher.register(registration);
        dispatcher.service(request, response);

        verify(context, never()).handleSecurity(request, response);
        verify(response, only()).sendError(HttpServletResponse.SC_NOT_FOUND);
    }
}
