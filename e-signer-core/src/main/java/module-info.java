/**
 * Core module for e-Signer.
 *
 * Provides business logic, services, models, and cryptographic operations.
 * Handles PDF manipulation, PKCS#11 token operations, signature rendering,
 * and batch signing orchestration.
 *
 * This module is UI-agnostic and can be reused in other contexts.
 */
module com.company.esigner.core {
    // Exports
    exports com.company.esigner.core.model;
    exports com.company.esigner.core.service;
    exports com.company.esigner.core.crypto;
    exports com.company.esigner.core.exception;
    exports com.company.esigner.core.util;

    // Required modules
    requires java.base;
    requires java.logging;
    requires java.security.jgss;

    // Third-party dependencies
    requires org.apache.pdfbox;
    requires org.apache.commons.lang3;
    requires commons.io;
    requires org.apache.xmlgraphics.batik.all;
    requires org.slf4j;
    requires ch.qos.logback.core;
    requires ch.qos.logback.classic;
}
