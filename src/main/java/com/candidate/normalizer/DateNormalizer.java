package com.candidate.normalizer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Normalizes dates to YYYY-MM format.
 * 
 * Requirement: Dates -> YYYY-MM format
 * 
 * Examples:
 * - "2020-05-15" -> "2020-05"
 * - "05/15/2020" -> "2020-05"
 * - "May 2020" -> "2020-05"
 * 
 * Design Decision:
 * - Supports multiple input formats
 * - Output always YYYY-MM (year-month only)
 * - Returns original if parsing fails (graceful degradation)
 */
public class DateNormalizer {

    private static final String[] INPUT_FORMATS = {
            "yyyy-MM-dd",      // ISO format
            "yyyy-MM",         // Already target format
            "dd/MM/yyyy",      // European
            "MM/dd/yyyy",      // American
            "dd-MM-yyyy",      // Hyphenated European
            "MM-dd-yyyy",      // Hyphenated American
            "yyyy/MM/dd",      // Slash separated
            "MMM yyyy",        // "May 2020"
            "MMMM yyyy",       // "May 2020"
            "MMM-yyyy",        // "May-2020"
            "MMMM-yyyy",       // "May-2020"
            "yyyy"             // Year only
    };

    private static final String OUTPUT_FORMAT = "yyyy-MM";

    /**
     * Normalize date to YYYY-MM format.
     * 
     * Strategy:
     * 1. Try parsing with each supported input format
     * 2. Format to YYYY-MM output
     * 3. Return original if all parsing fails
     * 
     * @param date Input date in various formats
     * @return Date in YYYY-MM format or original if parsing fails
     */
    public String normalize(String date) {
        if (date == null || date.trim().isEmpty()) {
            return date;
        }

        String trimmed = date.trim();

        // Try to parse with different formats
        for (String format : INPUT_FORMATS) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat(format);
                inputFormat.setLenient(false);
                Date parsedDate = inputFormat.parse(trimmed);

                // Format to standard output YYYY-MM
                SimpleDateFormat outputFormat = new SimpleDateFormat(OUTPUT_FORMAT);
                return outputFormat.format(parsedDate);
            } catch (ParseException e) {
                // Try next format
            }
        }

        // Special case: If already in YYYY-MM format, return as-is
        if (trimmed.matches("\\d{4}-\\d{2}")) {
            return trimmed;
        }

        // If no format matches, return original (graceful degradation)
        return trimmed;
    }

    /**
     * Validate if date is in YYYY-MM format.
     */
    public boolean isValidYYYYMM(String date) {
        if (date == null) {
            return false;
        }
        return date.matches("\\d{4}-\\d{2}");
    }
}
