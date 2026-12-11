// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.tck.bundles.servlet;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;
import org.osgi.util.tracker.ServiceTracker;
import org.osgi.util.tracker.ServiceTrackerCustomizer;
import org.papoose.test.bundles.share.Share;

import javax.servlet.ServletException;

/**
 * The activator of a test bundle. On start, it registers a {@link TestServlet} at {@link #ALIAS} in
 * each {@link HttpService} that it finds.
 */
public class Activator implements BundleActivator {
    /** The alias of the test servlet. */
    public static final String ALIAS = "/bundle";

    @Override
    public void start(final BundleContext context) throws Exception {
        ServiceReference reference = context.getServiceReference(Share.class.getName());
        final Share share = (Share) context.getService(reference);

        if (share == null) {
            throw new IllegalStateException("Share has not been started");
        }

        ServiceTracker tracker =
                new ServiceTracker(
                        context,
                        HttpService.class.getName(),
                        new ServiceTrackerCustomizer() {
                            public Object addingService(ServiceReference sr) {
                                try {
                                    HttpService service = (HttpService) context.getService(sr);

                                    service.registerServlet(
                                            ALIAS, new TestServlet(share), null, null);

                                    return service;
                                } catch (ServletException ignore) {
                                    // The servlet cannot be registered. The method returns null.
                                } catch (NamespaceException ignore) {
                                    // The alias is already registered. The method returns null.
                                }
                                return null;
                            }

                            public void modifiedService(
                                    ServiceReference reference, Object service) {}

                            public void removedService(
                                    ServiceReference reference, Object service) {}
                        });
        tracker.open(true);
    }

    @Override
    public void stop(BundleContext context) throws Exception {
        // normally one would be symmetric and unregister service but,
        // we are testing the service's ability to catch this
    }
}
