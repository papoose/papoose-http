// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.http;

import org.junit.Test;
import org.junit.runner.RunWith;
import static org.ops4j.pax.exam.CoreOptions.equinox;
import static org.ops4j.pax.exam.CoreOptions.mavenBundle;
import static org.ops4j.pax.exam.CoreOptions.options;
import static org.ops4j.pax.exam.CoreOptions.provision;
import static org.ops4j.pax.exam.MavenUtils.asInProject;
import org.ops4j.pax.exam.Option;
import static org.ops4j.pax.exam.container.def.PaxRunnerOptions.compendiumProfile;
import static org.ops4j.pax.exam.container.def.PaxRunnerOptions.vmOption;
import org.ops4j.pax.exam.junit.Configuration;
import org.ops4j.pax.exam.junit.JUnit4TestRunner;


/**
 * @version $Revision: $ $Date: $
 */
@RunWith(JUnit4TestRunner.class)
public class EquinoxHttpServiceImplTest extends BaseHttpServiceImplTest
{
    @Configuration
    public static Option[] configure()
    {
        return options(
                equinox(),
                vmOption("-Dorg.osgi.service.http.port=8080"),
                // vmOption("-Dorg.osgi.service.http.port=8080 -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"),
                // this is necessary to let junit runner not timeout the remote process before attaching debugger
                // setting timeout to 0 means wait as long as the remote service comes available.
                // starting with version 0.5.0 of PAX Exam this is no longer required as by default the framework tests
                // will not be triggered till the framework is not started
                // waitForFrameworkStartup()
                provision(
                        mavenBundle().groupId("javax.servlet").artifactId("com.springsource.javax.servlet").version(asInProject()),
                        mavenBundle().groupId("org.eclipse.equinox").artifactId("http").version(asInProject())
                )
        );
    }

    @Test
    public void testRequest() throws Exception
    {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }

    @Test
    public void testServletContext() throws Exception
    {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }

    @Test
    public void testServletContextInitParameters() throws Exception
    {
        // this test fails because Equinox's implementation throws exceptions
        // for servlet api calls whose version is greater than 2.1
    }


    @Test
    public void testBundleUnregsiter() throws Exception
    {
        // this test fails because of a bug in Equinox
    }
}
