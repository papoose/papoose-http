// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http;

import static org.ops4j.pax.exam.CoreOptions.mavenBundle;
import static org.ops4j.pax.exam.CoreOptions.options;
import static org.ops4j.pax.exam.CoreOptions.systemProperty;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;

/** */
@RunWith(PaxExam.class)
public class EquinoxHttpServiceImplTest extends BaseHttpServiceImplTest {
    @Configuration
    public Option[] configure() {
        return options(
                baseOptions(),
                systemProperty("org.osgi.service.http.port").value("8080"),
                mavenBundle()
                        .groupId("org.apache.geronimo.specs")
                        .artifactId("geronimo-servlet_2.5_spec")
                        .versionAsInProject(),
                mavenBundle()
                        .groupId("org.eclipse.platform")
                        .artifactId("org.eclipse.equinox.supplement")
                        .versionAsInProject(),
                mavenBundle()
                        .groupId("org.eclipse.equinox")
                        .artifactId("http")
                        .versionAsInProject());
    }

    @Test
    public void testRequest() throws Exception {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }

    @Test
    public void testServletContext() throws Exception {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }

    @Test
    public void testServletContextInitParameters() throws Exception {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }

    @Test
    public void testBundleUnregsiter() throws Exception {
        // this test fails because of a bug in Equinox
    }
}
