package com.candidate.normalizer;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

/**
 * Normalizes phone numbers to E.164 format using Google's libphonenumber.
 * 
 * Requirement: Phones - E.164 format whenever possible
 * 
 * E.164 format: +[country code][subscriber number]
 * Examples:
 * - "9876543210" -> "+919876543210" (India)
 * - "(555) 123-4567" -> "+15551234567" (US)
 * - "+44 20 7946 0958" -> "+442079460958" (UK)
 * 
 * Design Decision:
 * - Uses libphonenumber for robust international phone parsing
 * - Default region: US (configurable)
 * - Handles various input formats gracefully
 * - Returns original if parsing fails (never crashes)
 */
public class PhoneNormalizer {

    private final PhoneNumberUtil phoneUtil;
    private final String defaultRegion;

    /**
     * Constructor with default region US.
     */
    public PhoneNormalizer() {
        this("US");
    }

    /**
     * Constructor with custom default region.
     * 
     * @param defaultRegion ISO 3166-1 alpha-2 country code (e.g., "US", "IN", "GB")
     */
    public PhoneNormalizer(String defaultRegion) {
        this.phoneUtil = PhoneNumberUtil.getInstance();
        this.defaultRegion = defaultRegion;
    }

    /**
     * Normalize phone number to E.164 format.
     * 
     * Strategy:
     * 1. Try parsing with country code if present
     * 2. Try parsing with default region
     * 3. Return original if all parsing fails
     * 
     * Never throws exception - returns original on failure.
     * 
     * @param phone Input phone number in any format
     * @return E.164 formatted phone or original if parsing fails
     */
    public String normalize(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return phone;
        }

        String cleaned = phone.trim();

        String formatted = tryFormatAsE164(cleaned, defaultRegion);
        if (formatted != null) {
            return formatted;
        }

        if (cleaned.startsWith("+")) {
            formatted = tryFormatAsE164(cleaned, "ZZ");
            if (formatted != null) {
                return formatted;
            }
        }

        // Fallback: try parsing as digits with the default region when the input is a local number.
        String digitsOnly = cleaned.replaceAll("[^0-9]", "");
        if (digitsOnly.length() >= 10) {
            formatted = tryFormatAsE164(digitsOnly, defaultRegion);
            if (formatted != null) {
                return formatted;
            }
        }

        // Fallback: Return cleaned version (remove non-digits except +)
        return cleanPhoneNumber(cleaned);
    }

    private String tryFormatAsE164(String value, String region) {
        try {
            Phonenumber.PhoneNumber number = phoneUtil.parse(value, region);
            if (phoneUtil.isPossibleNumber(number)) {
                return phoneUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164);
            }
        } catch (NumberParseException ignored) {
            // Fall through to the next strategy.
        }
        return null;
    }

    /**
     * Fallback cleaning when parsing fails.
     * Keeps only digits and leading +.
     */
    private String cleanPhoneNumber(String phone) {
        if (phone.startsWith("+")) {
            return "+" + phone.substring(1).replaceAll("[^0-9]", "");
        }
        return phone.replaceAll("[^0-9]", "");
    }

    /**
     * Validate if a phone number is in valid E.164 format.
     */
    public boolean isValidE164(String phone) {
        if (phone == null || !phone.startsWith("+")) {
            return false;
        }

        try {
            Phonenumber.PhoneNumber number = phoneUtil.parse(phone, "ZZ");
            return phoneUtil.isValidNumber(number);
        } catch (NumberParseException e) {
            return false;
        }
    }
}
