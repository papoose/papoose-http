// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

import org.junit.After;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.ops4j.pax.exam.CoreOptions.mavenBundle;
import static org.ops4j.pax.exam.CoreOptions.options;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.http.HttpService;

import org.papoose.http.HttpServer;
import org.papoose.http.HttpServiceImpl;
import org.papoose.http.JettyHttpServer;
import org.papoose.tck.http.servlets.ServletContextTestServlet;


/**
 * @version $Revision: $ $Date: $
 */
@RunWith(PaxExam.class)
public class PapooseHttpServiceImplTest extends BaseHttpServiceImplTest
{
    private HttpServer server;
    private HttpServiceImpl httpService;
    private ServiceRegistration<?> registration;

    @Configuration
    public Option[] configure()
    {
        return options(
                baseOptions(),
                mavenBundle().groupId("org.apache.geronimo.specs").artifactId("geronimo-servlet_2.5_spec").versionAsInProject(),
                mavenBundle().groupId("org.mortbay.jetty").artifactId("jetty").versionAsInProject(),
                mavenBundle().groupId("org.mortbay.jetty").artifactId("jetty-util").versionAsInProject(),
                mavenBundle().groupId("org.papoose.cmpn").artifactId("papoose-http").versionAsInProject()
        );
    }

    @Before
    public void startup()
    {
        Properties properties = new Properties();

        properties.setProperty(HttpServer.HTTP_PORT, "8080");

        server = JettyHttpServer.generate(properties);

        server.start();

        httpService = new HttpServiceImpl(bundleContext, server.getServletDispatcher());

        httpService.start();

        registration = bundleContext.registerService(HttpService.class.getName(), httpService, null);
    }

    @After
    public void teardown()
    {
        registration.unregister();
        httpService.stop();
        server.stop();
    }
}
