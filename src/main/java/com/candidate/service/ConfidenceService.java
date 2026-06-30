package com.candidate.service;

import com.candidate.model.Candidate;

/**
 * DEPRECATED: Use EnhancedConfidenceService instead.
 * Kept for backwards compatibility only.
 */
@Deprecated
public class ConfidenceService {

    public double calculate(Candidate candidate, boolean hasCSV, boolean hasResume) {
        double baseConfidence = 0.0;

        // Base confidence from sources
        if (hasCSV && hasResume) {
            baseConfidence = 1.0;
        } else if (hasResume) {
            baseConfidence = 0.8;
        } else if (hasCSV) {
            baseConfidence = 0.9;
        }

        // Adjust based on completeness
        int totalFields = 0;
        int filledFields = 0;

        // Check critical fields
        if (candidate.getFullName() != null && !candidate.getFullName().isEmpty()) {
            filledFields++;
        }
        totalFields++;

        if (candidate.getEmails() != null && !candidate.getEmails().isEmpty()) {
            filledFields++;
        }
        totalFields++;

        if (candidate.getPhones() != null && !candidate.getPhones().isEmpty()) {
            filledFields++;
        }
        totalFields++;

        if (candidate.getSkills() != null && !candidate.getSkills().isEmpty()) {
            filledFields++;
        }
        totalFields++;

        // Completeness factor (0.0 to 1.0)
        double completenessFactor = (double) filledFields / totalFields;

        // Final confidence: base * completeness
        return baseConfidence * completenessFactor;
    }
}
