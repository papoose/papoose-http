Papoose OSGi HTTP Service
=====
<em>An OSGi HTTP Service implementation.</em>

[![Build](https://github.com/papoose/papoose-http/actions/workflows/build.yml/badge.svg)](https://github.com/papoose/papoose-http/actions/workflows/build.yml)
[![Coverage Status](https://coveralls.io/repos/github/papoose/papoose-http/badge.svg?branch=master)](https://coveralls.io/github/papoose/papoose-http?branch=master)
[![TCK](https://img.shields.io/endpoint?url=https://papoose.github.io/papoose-tck/papoose-http/tck.json)](https://github.com/papoose/papoose-tck/blob/gh-pages/papoose-http/STATUS.md)
[![TCK + tests coverage](https://img.shields.io/endpoint?url=https://papoose.github.io/papoose-tck/papoose-http/coverage.json)](https://github.com/papoose/papoose-tck/blob/gh-pages/papoose-http/STATUS.md)

An OSGi Service Platform normally provides users with access to services on the Internet and other networks. This access allows users to remotely retrieve information from, and send control to, services in an OSGi Service Platform using a standard web browser.

Bundle developers typically need to develop communication and user interface solutions for standard technologies such as HTTP, HTML, XML, and servlets.

The Http Service supports two standard techniques for this purpose:

* Registering servlets – A servlet is a Java object which implements the Java Servlet API. Registering a servlet in the Framework gives it control over some part of the Http Service URI name-space.
* Registering resources – Registering a resource allows HTML files, image files, and other static resources to be made visible in the Http Service URI name-space by the requesting bundle.

### More Resources ###

*  Discuss Papoose at [https://groups.google.com/g/papoose-r4](https://groups.google.com/g/papoose-r4)
*  Learn even more at [https://www.papoose-r4.org](https://www.papoose-r4.org)
*  Check out code at [https://github.com/papoose/papoose-http](https://github.com/papoose/papoose-http)
