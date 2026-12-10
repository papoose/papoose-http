// SPDX-FileCopyrightText: the original author or authors
// SPDX-License-Identifier: Apache-2.0

package org.papoose.http;

/**
 * A resource servlet throws this exception if it finds no resource for the request
 * path. The dispatcher then tries a shorter alias.
 */
class ResourceNotFoundException extends RuntimeException
{
}
