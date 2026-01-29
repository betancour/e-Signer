package com.company.esigner.core.crypto;

import com.company.esigner.core.exception.TokenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Manages PKCS#11 provider initialization and registration with Java Security.
 *
 * <p>
 * This class handles the dynamic loading and initialization of PKCS#11
 * providers
 * based on platform-specific library paths. It abstracts the differences
 * between
 * Windows DLLs, macOS dylibs, and Linux shared objects.
 * </p>
 *
 * <p>
 * <strong>Supported Tokens:</strong>
 * </p>
 * <ul>
 * <li>SafeNet eToken</li>
 * <li>Gemalto tokens</li>
 * <li>Nitgen tokens</li>
 * <li>YubiKey (when using PKCS#11 mode)</li>
 * <li>Any PKCS#11-compatible token</li>
 * </ul>
 *
 * <p>
 * <strong>Usage Example:</strong>
 * </p>
 *
 * <pre>
 * Pkcs11Provider pkcs11 = new Pkcs11Provider();
 * String libraryPath = pkcs11.getLibraryPathForPlatform("etoken");
 * pkcs11.initializeProvider(libraryPath);
 * </pre>
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 * @see TokenManager
 */
public class Pkcs11Provider {

    private static final Logger logger = LoggerFactory.getLogger(Pkcs11Provider.class);

    // PKCS#11 provider names
    private static final String PKCS11_PROVIDER_NAME = "SunPKCS11";

    // Platform-specific library paths
    private static final String WINDOWS_ETOKEN_PATH = "C:\\Program Files\\SafeNet\\Authentication Client\\cryptoki.dll";
    private static final String WINDOWS_NITGEN_PATH = "C:\\Program Files\\NITGEN\\CryptoKi\\CryptoKi.dll";
    private static final String WINDOWS_GEMALTO_PATH = "C:\\Program Files\\Gemalto\\IDGo\\IDGoCryptoKi.dll";
    private static final String WINDOWS_YUBIKEY_PATH = "C:\\Program Files\\Yubico\\Yubico PIV Tool\\bin\\ykcs11.dll";

    private static final String MACOS_ETOKEN_PATH = "/Library/SafeNet Authentication Client/libcrytoki.dylib";
    private static final String MACOS_NITGEN_PATH = "/usr/local/lib/libcrystoki.dylib";
    private static final String MACOS_GEMALTO_PATH = "/usr/local/lib/libIDGo.dylib";
    private static final String MACOS_YUBIKEY_PATH = "/usr/local/lib/libykcs11.dylib";

    private static final String LINUX_ETOKEN_PATH = "/usr/lib/libeToken.so.10";
    private static final String LINUX_NITGEN_PATH = "/usr/lib/libcrystoki.so";
    private static final String LINUX_GEMALTO_PATH = "/usr/lib/libIDGo.so";
    private static final String LINUX_YUBIKEY_PATH = "/usr/lib/libykcs11.so";

    /**
     * Determines the operating system type.
     *
     * @return the OS type: "windows", "macos", or "linux"
     */
    private static String getOsType() {
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (osName.contains("win")) {
            return "windows";
        } else if (osName.contains("mac")) {
            return "macos";
        } else if (osName.contains("linux")) {
            return "linux";
        } else {
            return "unknown";
        }
    }

    /**
     * Gets the platform-specific PKCS#11 library path for a token type.
     *
     * @param tokenType the type of token ("etoken", "nitgen", "gemalto", "yubikey")
     * @return the library path for the current platform, or null if not supported
     */
    public String getLibraryPathForPlatform(String tokenType) {
        Objects.requireNonNull(tokenType, "Token type cannot be null");
        String osType = getOsType();
        String normalizedType = tokenType.toLowerCase();

        return switch (osType) {
            case "windows" -> switch (normalizedType) {
                case "etoken" -> WINDOWS_ETOKEN_PATH;
                case "nitgen" -> WINDOWS_NITGEN_PATH;
                case "gemalto" -> WINDOWS_GEMALTO_PATH;
                case "yubikey" -> WINDOWS_YUBIKEY_PATH;
                default -> null;
            };
            case "macos" -> switch (normalizedType) {
                case "etoken" -> MACOS_ETOKEN_PATH;
                case "nitgen" -> MACOS_NITGEN_PATH;
                case "gemalto" -> MACOS_GEMALTO_PATH;
                case "yubikey" -> MACOS_YUBIKEY_PATH;
                default -> null;
            };
            case "linux" -> switch (normalizedType) {
                case "etoken" -> LINUX_ETOKEN_PATH;
                case "nitgen" -> LINUX_NITGEN_PATH;
                case "gemalto" -> LINUX_GEMALTO_PATH;
                case "yubikey" -> LINUX_YUBIKEY_PATH;
                default -> null;
            };
            default -> null;
        };
    }

    /**
     * Initializes a PKCS#11 provider with the specified library path.
     *
     * <p>
     * This method dynamically loads the PKCS#11 provider using reflection
     * to maintain compatibility with different Java versions and configurations.
     * </p>
     *
     * @param libraryPath the absolute path to the PKCS#11 library
     * @throws TokenException if the provider cannot be initialized
     */
    public void initializeProvider(String libraryPath) throws TokenException {
        Objects.requireNonNull(libraryPath, "Library path cannot be null");

        // Verify library exists
        File libraryFile = new File(libraryPath);
        if (!libraryFile.exists()) {
            String message = String.format(
                    "PKCS#11 library not found at: %s. Please install the token driver.",
                    libraryPath);
            logger.error(message);
            throw new TokenException(message);
        }

        try {
            logger.info("Initializing PKCS#11 provider with library: {}", libraryPath);

            // Try to get existing provider or create new one
            Provider existingProvider = Security.getProvider(PKCS11_PROVIDER_NAME);
            if (existingProvider != null) {
                logger.debug("PKCS#11 provider already registered");
                return;
            }

            // Use reflection to dynamically load the SunPKCS11 provider
            // This avoids hard dependency on proprietary APIs
            Class<?> sunPkcs11Class = Class.forName("sun.security.pkcs11.SunPKCS11");

            // Create a simple configuration string
            String config = "--name=SunPKCS11\nlibrary=" + libraryPath;

            // Instantiate the provider
            Object provider = sunPkcs11Class.getConstructor(String.class).newInstance(config);
            Provider pkcs11Provider = (Provider) provider;

            // Register the provider
            Security.addProvider(pkcs11Provider);
            logger.info("PKCS#11 provider initialized and registered successfully");

        } catch (ClassNotFoundException e) {
            String message = "SunPKCS11 provider class not found. This may occur on non-Sun JDK distributions.";
            logger.error(message, e);
            throw new TokenException(message, e);
        } catch (ReflectiveOperationException e) {
            String message = "Failed to initialize PKCS#11 provider: " + e.getMessage();
            logger.error(message, e);
            throw new TokenException(message, e);
        }
    }

    /**
     * Gets a list of available token types supported by this provider.
     *
     * @return an unmodifiable list of supported token types
     */
    public List<String> getSupportedTokenTypes() {
        return List.of("etoken", "nitgen", "gemalto", "yubikey");
    }

    /**
     * Checks if a PKCS#11 library is available on the current system.
     *
     * @param tokenType the type of token to check
     * @return true if the library exists, false otherwise
     */
    public boolean isLibraryAvailable(String tokenType) {
        String libraryPath = getLibraryPathForPlatform(tokenType);
        if (libraryPath == null) {
            return false;
        }
        File libraryFile = new File(libraryPath);
        return libraryFile.exists();
    }

    /**
     * Gets a list of available token types on the current system.
     *
     * @return a list of available token types
     */
    public List<String> getAvailableTokenTypes() {
        List<String> available = new ArrayList<>();
        for (String tokenType : getSupportedTokenTypes()) {
            if (isLibraryAvailable(tokenType)) {
                available.add(tokenType);
                logger.debug("Token type '{}' is available", tokenType);
            }
        }
        logger.info("Available token types: {}", available);
        return available;
    }
}
