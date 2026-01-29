/**
 * Cryptographic operations and PKCS#11 integration.
 *
 * Handles:
 * - PKCS#11 provider initialization and token discovery
 * - Digital signature generation with smart cards and USB tokens
 * - Hash computation (SHA-256, SHA-512, etc.)
 * - Certificate extraction and validation
 * - Signature algorithm selection based on token capabilities
 *
 * Abstracts platform-specific differences (Windows/macOS/Linux)
 * and token vendor variations (eToken, Nitgen, etc.).
 */
package com.company.esigner.core.crypto;
