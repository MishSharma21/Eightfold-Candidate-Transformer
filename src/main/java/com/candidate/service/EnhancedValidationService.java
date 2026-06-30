package com.candidate.service;

import com.candidate.model.Candidate;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Enhanced Validation Service.
 * 
 * Validates:
 * - Email format (RFC compliant)
 * - Phone format (E.164)
 * - Required fields
 * - Country codes
 * - Date formats
 * 
 * Returns structured validation results instead of just printing errors.
 */
public class EnhancedValidationService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern E164_PATTERN = Pattern.compile(
            "^\\+[1-9]\\d{1,14}$"
    );

    private static final Pattern YYYY_MM_PATTERN = Pattern.compile(
            "^\\d{4}-\\d{2}$"
    );

    private static final Pattern ISO_COUNTRY_PATTERN = Pattern.compile(
            "^[A-Z]{2}$"
    );

    private final PhoneNumberUtil phoneUtil;

    public EnhancedValidationService() {
        this.phoneUtil = PhoneNumberUtil.getInstance();
    }

    /**
     * Validate candidate and return detailed results.
     * 
     * @param candidate Candidate to validate
     * @return Validation result with all errors and warnings
     */
    public ValidationResult validate(Candidate candidate) {
        ValidationResult result = new ValidationResult();

        if (candidate == null) {
            result.addError("Candidate is null");
            return result;
        }

        // Validate required fields
        validateRequiredFields(candidate, result);

        // Validate emails
        validateEmails(candidate, result);

        // Validate phones
        validatePhones(candidate, result);

        // Validate dates
        validateDates(candidate, result);

        // Validate location/country
        validateLocation(candidate, result);

        return result;
    }

    /**
     * Validate required fields.
     */
    private void validateRequiredFields(Candidate candidate, ValidationResult result) {
        // full_name is required
        if (candidate.getFullName() == null || candidate.getFullName().trim().isEmpty()) {
            result.addError("Required field 'full_name' is missing");
        }

        // At least one contact method required (email or phone)
        boolean hasContact = false;
        if (candidate.getEmails() != null && !candidate.getEmails().isEmpty()) {
            hasContact = true;
        }
        if (candidate.getPhones() != null && !candidate.getPhones().isEmpty()) {
            hasContact = true;
        }
        
        if (!hasContact) {
            result.addWarning("No contact information (email or phone) provided");
        }
    }

    /**
     * Validate email formats.
     */
    private void validateEmails(Candidate candidate, ValidationResult result) {
        if (candidate.getEmails() != null) {
            for (String email : candidate.getEmails()) {
                if (email == null || email.trim().isEmpty()) {
                    result.addWarning("Empty email in list");
                } else if (!EMAIL_PATTERN.matcher(email).matches()) {
                    result.addError("Invalid email format: " + email);
                }
            }
        }
    }

    /**
     * Validate phone formats (E.164).
     */
    private void validatePhones(Candidate candidate, ValidationResult result) {
        if (candidate.getPhones() != null) {
            for (String phone : candidate.getPhones()) {
                if (phone == null || phone.trim().isEmpty()) {
                    result.addWarning("Empty phone in list");
                    continue;
                }

                // Check E.164 format
                if (!E164_PATTERN.matcher(phone).matches()) {
                    result.addWarning("Phone not in E.164 format: " + phone);
                    continue;
                }

                // Validate using libphonenumber
                try {
                    Phonenumber.PhoneNumber number = phoneUtil.parse(phone, "ZZ");
                    if (!phoneUtil.isValidNumber(number)) {
                        result.addWarning("Invalid phone number: " + phone);
                    }
                } catch (NumberParseException e) {
                    result.addWarning("Cannot parse phone number: " + phone);
                }
            }
        }
    }

    /**
     * Validate date formats in experience and education.
     */
    private void validateDates(Candidate candidate, ValidationResult result) {
        // Validate experience dates
        if (candidate.getExperience() != null) {
            for (int i = 0; i < candidate.getExperience().size(); i++) {
                var exp = candidate.getExperience().get(i);
                if (exp.getStartDate() != null && !exp.getStartDate().isEmpty()) {
                    if (!YYYY_MM_PATTERN.matcher(exp.getStartDate()).matches()) {
                        result.addWarning("Experience[" + i + "].startDate not in YYYY-MM format: " + exp.getStartDate());
                    }
                }
                if (exp.getEndDate() != null && !exp.getEndDate().isEmpty()) {
                    if (!YYYY_MM_PATTERN.matcher(exp.getEndDate()).matches()) {
                        result.addWarning("Experience[" + i + "].endDate not in YYYY-MM format: " + exp.getEndDate());
                    }
                }
            }
        }

        // Validate education dates
        if (candidate.getEducation() != null) {
            for (int i = 0; i < candidate.getEducation().size(); i++) {
                var edu = candidate.getEducation().get(i);
                if (edu.getStartDate() != null && !edu.getStartDate().isEmpty()) {
                    if (!YYYY_MM_PATTERN.matcher(edu.getStartDate()).matches()) {
                        result.addWarning("Education[" + i + "].startDate not in YYYY-MM format: " + edu.getStartDate());
                    }
                }
                if (edu.getEndDate() != null && !edu.getEndDate().isEmpty()) {
                    if (!YYYY_MM_PATTERN.matcher(edu.getEndDate()).matches()) {
                        result.addWarning("Education[" + i + "].endDate not in YYYY-MM format: " + edu.getEndDate());
                    }
                }
            }
        }
    }

    /**
     * Validate location format (should be ISO-3166 Alpha-2 if country code).
     */
    private void validateLocation(Candidate candidate, ValidationResult result) {
        if (candidate.getLocation() != null && !candidate.getLocation().isEmpty()) {
            String location = candidate.getLocation().trim();
            
            // If it looks like a country code, validate it
            if (location.length() == 2 && location.matches("[A-Z]{2}")) {
                if (!ISO_COUNTRY_PATTERN.matcher(location).matches()) {
                    result.addWarning("Location appears to be country code but not uppercase: " + location);
                }
            }
        }
    }

    /**
     * Validation result containing errors and warnings.
     */
    public static class ValidationResult {
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public void addError(String error) {
            errors.add(error);
        }

        public void addWarning(String warning) {
            warnings.add(warning);
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public boolean isValid() {
            return errors.isEmpty();
        }

        public boolean hasWarnings() {
            return !warnings.isEmpty();
        }

        public void printResults() {
            if (!errors.isEmpty()) {
                System.err.println("=== VALIDATION ERRORS ===");
                for (String error : errors) {
                    System.err.println("  ERROR: " + error);
                }
            }

            if (!warnings.isEmpty()) {
                System.err.println("=== VALIDATION WARNINGS ===");
                for (String warning : warnings) {
                    System.err.println("  WARNING: " + warning);
                }
            }

            if (errors.isEmpty() && warnings.isEmpty()) {
                System.out.println("✓ Validation passed with no errors or warnings");
            } else if (errors.isEmpty()) {
                System.out.println("✓ Validation passed (with " + warnings.size() + " warnings)");
            } else {
                System.err.println("✗ Validation failed with " + errors.size() + " errors");
            }
        }
    }
}
