// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** */
public class ResourceServletWrapperTest {
    @Test
    public void testInputCloseFailureStillClosesOutput() {
        final boolean[] outputClosed = {false};

        try {
            ResourceServletWrapper.copyResource(
                    new ByteArrayInputStream("resource".getBytes(StandardCharsets.ISO_8859_1)) {
                        @Override
                        public void close() throws IOException {
                            throw new IOException("close failed");
                        }
                    },
                    new ByteArrayOutputStream() {
                        @Override
                        public void close() {
                            outputClosed[0] = true;
                        }
                    });
            fail("Expected the input close failure");
        } catch (IOException expected) {
            assertTrue(outputClosed[0]);
        }
    }
}
