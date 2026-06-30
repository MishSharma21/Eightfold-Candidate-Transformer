package com.candidate.service;

import com.candidate.model.Candidate;
import java.util.regex.Pattern;

/**
 * DEPRECATED: Use EnhancedValidationService instead.
 * Kept for backwards compatibility only.
 */
@Deprecated
public class ValidationService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?\\d{10,15}$"
    );

    public boolean validate(Candidate candidate) {
        if (candidate == null) {
            return false;
        }

        // Validate emails
        if (candidate.getEmails() != null) {
            for (String email : candidate.getEmails()) {
                if (email != null && !email.isEmpty() && !isValidEmail(email)) {
                    System.err.println("Invalid email: " + email);
                }
            }
        }

        // Validate phones
        if (candidate.getPhones() != null) {
            for (String phone : candidate.getPhones()) {
                if (phone != null && !phone.isEmpty() && !isValidPhone(phone)) {
                    System.err.println("Invalid phone: " + phone);
                }
            }
        }

        // Check required fields
        if (candidate.getFullName() == null || candidate.getFullName().trim().isEmpty()) {
            System.err.println("Warning: Name is missing");
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isValidPhone(String phone) {
        return PHONE_PATTERN.matcher(phone).matches();
    }
}
