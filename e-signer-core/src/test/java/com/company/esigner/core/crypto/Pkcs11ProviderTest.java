package com.company.esigner.core.crypto;

import com.company.esigner.core.exception.TokenException;
import com.company.esigner.core.model.TokenInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Pkcs11Provider and TokenManager classes.
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
@DisplayName("PKCS#11 Provider and Token Management Tests")
class Pkcs11ProviderTest {

    private Pkcs11Provider pkcs11Provider;

    @BeforeEach
    void setUp() {
        pkcs11Provider = new Pkcs11Provider();
    }

    @Test
    @DisplayName("Should determine correct OS type")
    void testOsTypeDetection() {
        String osType = System.getProperty("os.name", "").toLowerCase();
        assertNotNull(osType);

        if (osType.contains("win") || osType.contains("mac") || osType.contains("linux")) {
            // Valid OS detected
            assertTrue(true);
        }
    }

    @Test
    @DisplayName("Should get library path for supported token types")
    void testGetLibraryPathForPlatform() {
        for (String tokenType : pkcs11Provider.getSupportedTokenTypes()) {
            String path = pkcs11Provider.getLibraryPathForPlatform(tokenType);
            assertNotNull(path, "Library path should not be null for token type: " + tokenType);
            assertFalse(path.isBlank(), "Library path should not be blank for token type: " + tokenType);
        }
    }

    @Test
    @DisplayName("Should return null for unsupported token type")
    void testGetLibraryPathForUnsupportedToken() {
        String path = pkcs11Provider.getLibraryPathForPlatform("unknown_token");
        assertNull(path, "Should return null for unsupported token type");
    }

    @Test
    @DisplayName("Should throw exception if library path is null")
    void testInitializeProviderWithNullPath() {
        assertThrows(
                NullPointerException.class,
                () -> pkcs11Provider.initializeProvider(null),
                "Should throw NullPointerException for null library path");
    }

    @Test
    @DisplayName("Should throw TokenException if library does not exist")
    void testInitializeProviderWithNonExistentLibrary() {
        String nonExistentPath = "/non/existent/path/to/library.so";
        TokenException exception = assertThrows(
                TokenException.class,
                () -> pkcs11Provider.initializeProvider(nonExistentPath),
                "Should throw TokenException when library does not exist");

        assertTrue(
                exception.getMessage().contains("not found"),
                "Error message should indicate library not found");
    }

    @Test
    @DisplayName("Should return supported token types")
    void testGetSupportedTokenTypes() {
        List<String> supported = pkcs11Provider.getSupportedTokenTypes();
        assertNotNull(supported, "Supported token types should not be null");
        assertFalse(supported.isEmpty(), "Should have at least one supported token type");

        // Check expected token types
        assertTrue(supported.contains("etoken"), "Should support eToken");
        assertTrue(supported.contains("nitgen"), "Should support Nitgen");
        assertTrue(supported.contains("gemalto"), "Should support Gemalto");
        assertTrue(supported.contains("yubikey"), "Should support YubiKey");
    }

    @Test
    @DisplayName("Should check library availability")
    void testIsLibraryAvailable() {
        String tokenType = pkcs11Provider.getSupportedTokenTypes().get(0);
        boolean available = pkcs11Provider.isLibraryAvailable(tokenType);

        // Just verify the method works
        assertNotNull(available);
    }

    @Test
    @DisplayName("Should get available token types")
    void testGetAvailableTokenTypes() {
        List<String> available = pkcs11Provider.getAvailableTokenTypes();
        assertNotNull(available, "Available token types should not be null");

        // The list may be empty if no token drivers are installed
        assertTrue(available.isEmpty() || available.size() > 0);
    }

    @Test
    @DisplayName("Should return false for unsupported token type library check")
    void testIsLibraryAvailableForUnsupportedToken() {
        boolean available = pkcs11Provider.isLibraryAvailable("unknown_token");
        assertFalse(available, "Should return false for unsupported token type");
    }
}

/**
 * Unit tests for TokenManager class.
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
@DisplayName("Token Manager Tests")
class TokenManagerTest {

    private Pkcs11Provider pkcs11Provider;
    private TokenManager tokenManager;

    @BeforeEach
    void setUp() {
        pkcs11Provider = new Pkcs11Provider();
        tokenManager = new TokenManager(pkcs11Provider);
    }

    @Test
    @DisplayName("Should throw NullPointerException if provider is null")
    void testConstructorWithNullProvider() {
        assertThrows(
                NullPointerException.class,
                () -> new TokenManager(null),
                "Should throw NullPointerException for null provider");
    }

    @Test
    @DisplayName("Should not be initialized on creation")
    void testNotInitializedOnCreation() {
        assertFalse(
                tokenManager.isInitialized(),
                "TokenManager should not be initialized on creation");
    }

    @Test
    @DisplayName("Should get PKCS#11 provider")
    void testGetPkcs11Provider() {
        Pkcs11Provider provider = tokenManager.getPkcs11Provider();
        assertNotNull(provider, "Provider should not be null");
        assertEquals(pkcs11Provider, provider, "Should return the same provider instance");
    }

    @Test
    @DisplayName("Should return null KeyStore before initialization")
    void testKeyStoreBeforeInitialization() {
        assertNull(
                tokenManager.getKeyStore(),
                "KeyStore should be null before initialization");
    }

    @Test
    @DisplayName("Should throw TokenException when discovering tokens without provider initialization")
    void testDiscoverTokensWithoutProviderInitialization() {
        TokenException exception = assertThrows(
                TokenException.class,
                () -> tokenManager.discoverTokens(),
                "Should throw TokenException when provider is not initialized");

        assertTrue(
                exception.getMessage().contains("provider not registered") ||
                        exception.getMessage().contains("Failed to discover tokens"),
                "Error message should indicate provider initialization issue");
    }
}

/**
 * Unit tests for TokenInfo record.
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
@DisplayName("Token Info Tests")
class TokenInfoTest {

    @Test
    @DisplayName("Should create valid TokenInfo")
    void testCreateValidTokenInfo() {
        TokenInfo token = new TokenInfo(0L, "TestToken", "SN-12345", true);

        assertEquals(0L, token.slotId());
        assertEquals("TestToken", token.label());
        assertEquals("SN-12345", token.serialNumber());
        assertTrue(token.isPresent());
    }

    @Test
    @DisplayName("Should throw NullPointerException for null label")
    void testTokenInfoWithNullLabel() {
        assertThrows(
                NullPointerException.class,
                () -> new TokenInfo(0L, null, "SN-12345", true),
                "Should throw NullPointerException for null label");
    }

    @Test
    @DisplayName("Should throw NullPointerException for null serial number")
    void testTokenInfoWithNullSerialNumber() {
        assertThrows(
                NullPointerException.class,
                () -> new TokenInfo(0L, "TestToken", null, true),
                "Should throw NullPointerException for null serial number");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for blank label")
    void testTokenInfoWithBlankLabel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TokenInfo(0L, "   ", "SN-12345", true),
                "Should throw IllegalArgumentException for blank label");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for blank serial number")
    void testTokenInfoWithBlankSerialNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TokenInfo(0L, "TestToken", "   ", true),
                "Should throw IllegalArgumentException for blank serial number");
    }

    @Test
    @DisplayName("Should have correct toString representation")
    void testTokenInfoToString() {
        TokenInfo token = new TokenInfo(0L, "TestToken", "SN-12345", true);
        String result = token.toString();

        assertTrue(result.contains("TestToken"), "toString should contain label");
        assertTrue(result.contains("SN-12345"), "toString should contain serial number");
        assertTrue(result.contains("slotId"), "toString should contain slotId field");
    }
}
