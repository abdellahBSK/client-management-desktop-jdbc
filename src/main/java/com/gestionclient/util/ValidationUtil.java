package com.gestionclient.util;

import java.util.regex.Pattern;

/**
 * Stateless utility class for input validation.
 *
 * <p>All methods are static; this class is not instantiable.
 * The service layer calls these helpers before delegating to the DAO,
 * keeping validation logic out of both the UI and the DAO.</p>
 */
public final class ValidationUtil {

    // ── Compiled regex patterns (compiled once, used many times) ─────────────

    /**
     * RFC 5322-simplified email pattern.
     * Validates the most common real-world email formats.
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    /**
     * Phone pattern: optional + prefix, then 7–15 digits, spaces, dashes allowed.
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[0-9][\\d\\s\\-]{6,19}$"
    );

    // ── Constructor ──────────────────────────────────────────────────────────

    /** Utility class — not instantiable. */
    private ValidationUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the given value is {@code null} or blank.
     *
     * @param value the string to check
     * @return {@code true} when null or blank
     */
    public static boolean isNullOrBlank(final String value) {
        return value == null || value.isBlank();
    }

    /**
     * Asserts that a field value is non-null and non-blank.
     *
     * @param value     the string to validate
     * @param fieldName human-readable field label (used in error message)
     * @throws AppException if validation fails
     */
    public static void requireNonBlank(final String value, final String fieldName) {
        if (isNullOrBlank(value)) {
            throw new AppException("Le champ '" + fieldName + "' est obligatoire.");
        }
    }

    /**
     * Validates email format. Allows null/blank (email is optional in the model).
     *
     * @param email the email string to validate
     * @throws AppException if email is non-blank but malformed
     */
    public static void validateEmail(final String email) {
        if (email != null && !email.isBlank() && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new AppException("L'adresse email '" + email + "' n'est pas valide.");
        }
    }

    /**
     * Validates phone number format. Allows null/blank (phone is optional).
     *
     * @param phone the phone string to validate
     * @throws AppException if phone is non-blank but malformed
     */
    public static void validatePhone(final String phone) {
        if (phone != null && !phone.isBlank() && !PHONE_PATTERN.matcher(phone).matches()) {
            throw new AppException("Le numéro de téléphone '" + phone + "' n'est pas valide.");
        }
    }

    /**
     * Validates that a string does not exceed a maximum length.
     *
     * @param value     the string to check
     * @param maxLength maximum allowed character count
     * @param fieldName human-readable field label (used in error message)
     * @throws AppException if value exceeds maxLength
     */
    public static void validateMaxLength(final String value, final int maxLength,
                                         final String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new AppException(
                "Le champ '" + fieldName + "' ne peut pas dépasser " + maxLength + " caractères."
            );
        }
    }
}
