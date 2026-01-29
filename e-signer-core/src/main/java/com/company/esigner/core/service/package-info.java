/**
 * Service layer providing high-level business operations.
 *
 * Key services include:
 * - {@code TokenService}: PKCS#11 token detection and management
 * - {@code PdfSignatureService}: PDF signing operations
 * - {@code SvgRendererService}: SVG-to-image conversion for signature rendering
 * - {@code BatchSigningService}: Orchestration of batch document signing
 * - {@code DocumentPreviewService}: PDF content preview and rendering
 * - {@code ConfigurationService}: Application settings management
 *
 * Services use dependency injection and follow the Single Responsibility Principle.
 */
package com.company.esigner.core.service;
