package com.company.esigner.core.model;

import java.util.Objects;

/**
 * Represents information about a detected PKCS#11 token/smart card.
 *
 * <p>
 * This record captures the essential information needed to identify and
 * interact
 * with a token, including its label, serial number, and physical slot location.
 * </p>
 *
 * @param slotId       the slot ID where the token is located
 * @param label        the label/name of the token
 * @param serialNumber the serial number of the token
 * @param isPresent    whether the token is currently present
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
public record TokenInfo(
        long slotId,
        String label,
        String serialNumber,
        boolean isPresent) {

    /**
     * Compact constructor for validation.
     */
    public TokenInfo {
        Objects.requireNonNull(label, "Token label cannot be null");
        Objects.requireNonNull(serialNumber, "Serial number cannot be null");
        if (label.isBlank()) {
            throw new IllegalArgumentException("Token label cannot be blank");
        }
        if (serialNumber.isBlank()) {
            throw new IllegalArgumentException("Serial number cannot be blank");
        }
    }

    @Override
    public String toString() {
        return String.format(
                "TokenInfo{slotId=%d, label='%s', serialNumber='%s', isPresent=%s}",
                slotId, label, serialNumber, isPresent);
    }
}
