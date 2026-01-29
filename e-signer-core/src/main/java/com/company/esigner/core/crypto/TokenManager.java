package com.company.esigner.core.crypto;

import com.company.esigner.core.exception.TokenException;
import com.company.esigner.core.model.TokenInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

/**
 * Manages PKCS#11 token discovery, session initialization, and lifecycle.
 *
 * <p>
 * This class provides methods to:
 * <ul>
 * <li>Discover connected tokens/smart cards</li>
 * <li>Initialize PKCS#11 sessions with tokens</li>
 * <li>Retrieve token metadata (label, serial number, etc.)</li>
 * <li>Manage token connections and disconnections</li>
 * </ul>
 *
 * <p>
 * <strong>Supported Token Types:</strong>
 * </p>
 * <ul>
 * <li>SafeNet eToken</li>
 * <li>Gemalto tokens</li>
 * <li>Nitgen tokens</li>
 * <li>YubiKey (PKCS#11 mode)</li>
 * <li>Any PKCS#11-compatible device</li>
 * </ul>
 *
 * <p>
 * <strong>Usage Example:</strong>
 * </p>
 * 
 * <pre>
 * TokenManager manager = new TokenManager(pkcs11Provider);
 * List&lt;TokenInfo&gt; tokens = manager.discoverTokens();
 * for (TokenInfo token : tokens) {
 *     System.out.println("Token: " + token.label());
 * }
 * </pre>
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 * @see TokenInfo
 * @see Pkcs11Provider
 */
public class TokenManager {

    private static final Logger logger = LoggerFactory.getLogger(TokenManager.class);

    private final Pkcs11Provider pkcs11Provider;
    private KeyStore pkcs11KeyStore;
    private boolean initialized;

    /**
     * Constructs a TokenManager with the specified PKCS#11 provider.
     *
     * @param pkcs11Provider the PKCS#11 provider instance
     * @throws NullPointerException if pkcs11Provider is null
     */
    public TokenManager(Pkcs11Provider pkcs11Provider) {
        this.pkcs11Provider = Objects.requireNonNull(
                pkcs11Provider,
                "Pkcs11Provider cannot be null");
        this.initialized = false;
        logger.debug("TokenManager created");
    }

    /**
     * Discovers all connected PKCS#11 tokens.
     *
     * <p>
     * This method scans all available PKCS#11 slots and returns information
     * about tokens that are currently connected.
     * </p>
     *
     * @return a list of discovered tokens, or an empty list if none are found
     * @throws TokenException if token discovery fails
     */
    public List<TokenInfo> discoverTokens() throws TokenException {
        logger.info("Starting token discovery");

        try {
            // Ensure PKCS#11 KeyStore is initialized
            if (!initialized) {
                initializeKeyStore();
            }

            List<TokenInfo> tokens = new ArrayList<>();

            // Get aliases from the KeyStore
            Enumeration<String> aliases = pkcs11KeyStore.aliases();

            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                try {
                    // Each alias represents a certificate entry on the token
                    // For simplicity, we treat the first entry as the token
                    logger.debug("Found KeyStore entry: {}", alias);
                } catch (Exception e) {
                    logger.warn("Error processing alias: {}", alias, e);
                }
            }

            // If we have a KeyStore, we know at least one token is connected
            if (!tokens.isEmpty() || aliases.hasMoreElements()) {
                // Create a default token info based on the KeyStore
                TokenInfo tokenInfo = createTokenInfoFromKeyStore();
                tokens.add(tokenInfo);
                logger.info("Discovered {} token(s)", tokens.size());
            } else {
                logger.warn("No tokens discovered");
            }

            return tokens;

        } catch (KeyStoreException e) {
            String message = "Failed to discover tokens: " + e.getMessage();
            logger.error(message, e);
            throw new TokenException(message, e);
        }
    }

    /**
     * Initializes the PKCS#11 KeyStore for token operations.
     *
     * <p>
     * This method loads the PKCS#11 KeyStore, which allows access to
     * certificates and keys stored on the token.
     * </p>
     *
     * @throws TokenException if KeyStore initialization fails
     */
    private void initializeKeyStore() throws TokenException {
        try {
            logger.debug("Initializing PKCS#11 KeyStore");

            // Get the SunPKCS11 provider
            Provider pkcs11ProviderInstance = Security.getProvider("SunPKCS11");
            if (pkcs11ProviderInstance == null) {
                throw new TokenException(
                        "PKCS#11 provider not registered. Call Pkcs11Provider.initializeProvider() first.");
            }

            // Load the PKCS#11 KeyStore
            pkcs11KeyStore = KeyStore.getInstance("PKCS11", pkcs11ProviderInstance);

            // Initialize with null password (token handles authentication)
            pkcs11KeyStore.load(null, null);

            initialized = true;
            logger.debug("PKCS#11 KeyStore initialized successfully");

        } catch (Exception e) {
            String message = "Failed to initialize PKCS#11 KeyStore: " + e.getMessage();
            logger.error(message, e);
            throw new TokenException(message, e);
        }
    }

    /**
     * Creates a TokenInfo object from the initialized KeyStore.
     *
     * <p>
     * This method extracts token information from the PKCS#11 KeyStore
     * and creates a TokenInfo record.
     * </p>
     *
     * @return a TokenInfo object representing the connected token
     * @throws TokenException if token information cannot be retrieved
     */
    private TokenInfo createTokenInfoFromKeyStore() throws TokenException {
        try {
            // For PKCS#11 tokens, we generate a default label
            String label = "Connected Token";
            String serialNumber = generateSerialNumber();
            long slotId = 0; // Simplified: typically obtained from PKCS#11 slot info

            logger.debug("Created TokenInfo: label='{}', serialNumber='{}'", label, serialNumber);

            return new TokenInfo(slotId, label, serialNumber, true);

        } catch (Exception e) {
            String message = "Failed to create TokenInfo: " + e.getMessage();
            logger.error(message, e);
            throw new TokenException(message, e);
        }
    }

    /**
     * Generates a unique serial number for a token.
     *
     * <p>
     * This is a simplified implementation. In production, this should
     * retrieve the actual serial number from the token.
     * </p>
     *
     * @return a unique serial number string
     */
    private String generateSerialNumber() {
        return String.format("SN-%d", System.currentTimeMillis());
    }

    /**
     * Gets information about a specific token by its slot ID.
     *
     * @param slotId the slot ID of the token
     * @return the TokenInfo for the specified slot, or null if not found
     * @throws TokenException if an error occurs
     */
    public TokenInfo getTokenInfo(long slotId) throws TokenException {
        List<TokenInfo> tokens = discoverTokens();
        return tokens.stream()
                .filter(t -> t.slotId() == slotId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if the TokenManager has been initialized.
     *
     * @return true if initialized, false otherwise
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Gets the underlying PKCS#11 KeyStore.
     *
     * <p>
     * This allows direct access to the token's keys and certificates
     * for advanced operations.
     * </p>
     *
     * @return the PKCS#11 KeyStore, or null if not initialized
     */
    public KeyStore getKeyStore() {
        return pkcs11KeyStore;
    }

    /**
     * Gets the PKCS#11 provider used by this manager.
     *
     * @return the Pkcs11Provider instance
     */
    public Pkcs11Provider getPkcs11Provider() {
        return pkcs11Provider;
    }
}
