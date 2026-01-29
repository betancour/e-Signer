/**
 * Custom exceptions for the e-Signer core module.
 *
 * Exception hierarchy:
 * - {@code ESignerException}: Base unchecked exception
 * - {@code TokenException}: Token detection, connection, or operation failures
 * - {@code CryptoException}: Cryptographic operation failures
 * - {@code PdfException}: PDF manipulation failures
 * - {@code ConfigurationException}: Configuration loading/validation failures
 * - {@code BatchSigningException}: Batch operation failures
 *
 * All exceptions provide context and root cause information for effective debugging.
 */
package com.company.esigner.core.exception;
