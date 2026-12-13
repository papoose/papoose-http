// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.ops4j.pax.exam.CoreOptions.mavenBundle;
import static org.ops4j.pax.exam.CoreOptions.options;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;
import org.osgi.framework.ServiceReference;
import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.util.tracker.ServiceTracker;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** */
@RunWith(PaxExam.class)
public class FelixHttpServiceImplTest extends BaseHttpServiceImplTest {
    private static final long STARTUP_TIMEOUT_MS = 30000;

    @Configuration
    public Option[] configure() {
        return options(
                baseOptions(),
                mavenBundle()
                        .groupId("org.apache.felix")
                        .artifactId("org.apache.felix.http.jetty")
                        .versionAsInProject());
    }

    /**
     * Waits until the Felix bundle registers the HTTP service and port 8080 accepts connections.
     * The Felix bundle starts Jetty on its own thread. The Felix bundle registers the HTTP service
     * while Jetty starts, before Jetty opens the port.
     *
     * @throws Exception if the service or the port is not ready before the timeout
     */
    @Before
    public void awaitHttpService() throws Exception {
        ServiceTracker<HttpService, HttpService> tracker =
                new ServiceTracker<>(bundleContext, HttpService.class, null);
        tracker.open();
        try {
            assertNotNull(tracker.waitForService(STARTUP_TIMEOUT_MS));
        } finally {
            tracker.close();
        }

        long deadline = System.currentTimeMillis() + STARTUP_TIMEOUT_MS;
        while (true) {
            try (Socket ignored = new Socket("localhost", 8080)) {
                return;
            } catch (ConnectException e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
                Thread.sleep(50);
            }
        }
    }

    @Test
    public void testServletContextInitParameters() throws Exception {
        // Felix does not provide access to init parameters from the servlet context
    }

    @Test
    public void testResourceAbsolute() throws Exception {
        // https://issues.apache.org/jira/browse/FELIX-2386
    }

    @Test
    public void testRegisterNullServlet() throws Exception {
        // https://issues.apache.org/jira/browse/FELIX-2387
    }

    /**
     * Workaround for FELIX-2386
     *
     * @throws Exception if an error occurs while testing
     */
    @Test
    public void testResourceContextSharing() throws Exception {
        ServiceReference<HttpService> sr = bundleContext.getServiceReference(HttpService.class);
        HttpService service = bundleContext.getService(sr);

        HttpContext context =
                new HttpContext() {
                    public boolean handleSecurity(
                            HttpServletRequest request, HttpServletResponse response)
                            throws IOException {
                        return true;
                    }

                    public URL getResource(String name) {
                        return BaseHttpServiceImplTest.class.getResource("/" + name);
                    }

                    public String getMimeType(String name) {
                        return null;
                    }
                };

        service.registerResources("/a/b", "/org/papoose/tck", context);
        service.registerResources("/a/c", "/org/papoose/tck", context);

        URL url = new URL("http://localhost:8080/a/b/http/BaseHttpServiceImplTest.class");

        DataInputStream reader = new DataInputStream(url.openStream());

        assertEquals((byte) 0xca, reader.readByte());
        assertEquals((byte) 0xfe, reader.readByte());

        assertEquals((byte) 0xba, reader.readByte());
        assertEquals((byte) 0xbe, reader.readByte());

        url = new URL("http://localhost:8080/a/c/http/BaseHttpServiceImplTest.class");

        reader = new DataInputStream(url.openStream());

        assertEquals((byte) 0xca, reader.readByte());
        assertEquals((byte) 0xfe, reader.readByte());

        assertEquals((byte) 0xba, reader.readByte());
        assertEquals((byte) 0xbe, reader.readByte());

        service.unregister("/a/b");
        service.unregister("/a/c");

        try {
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            if (conn.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) {
                throw new IOException("404");
            }
            fail("Resource improperly available");
        } catch (IOException e) {
        }
    }

    @Test
    public void testBundleUnregsiter() throws Exception {
        // https://issues.apache.org/jira/browse/FELIX-2394
    }
}
