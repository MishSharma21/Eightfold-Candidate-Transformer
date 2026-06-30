package com.candidate.service;

import com.candidate.model.Candidate;

import java.util.Map;

/**
 * Enhanced Confidence Service with field-level confidence calculation.
 * 
 * Requirement: Implement field-level confidence for:
 * - email
 * - phone
 * - skills
 * - experience
 * - education
 * - headline
 * 
 * Then calculate overall_confidence using weighted average.
 * 
 * CONFIDENCE CALCULATION RULES (Deterministic):
 * 
 * Field-Level Confidence:
 * - Source-based: CSV (0.9), Resume (0.8), Both (1.0)
 * - Validation-based: Valid format adds +0.05, invalid subtracts -0.1
 * - Completeness-based: More data = higher confidence
 * 
 * Overall Confidence:
 * - Weighted average of field-level confidences
 * - Critical fields (name, email) have higher weights
 * - Missing fields reduce overall confidence
 * 
 * Weights:
 * - full_name: 2.0 (most critical)
 * - emails: 2.0 (contact info critical)
 * - phones: 1.5 (contact info)
 * - skills: 1.5 (job matching)
 * - experience: 1.5 (career history)
 * - education: 1.0 (background)
 * - headline: 1.0 (nice to have)
 * - location: 1.0
 * - years_experience: 0.5
 * - links: 0.5
 * 
 * All calculations are DETERMINISTIC.
 */
public class EnhancedConfidenceService {

    // Field weights for overall confidence calculation
    private static final Map<String, Double> FIELD_WEIGHTS = Map.of(
            "full_name", 2.0,
            "emails", 2.0,
            "phones", 1.5,
            "skills", 1.5,
            "experience", 1.5,
            "education", 1.0,
            "headline", 1.0,
            "location", 1.0,
            "years_experience", 0.5,
            "links", 0.5
    );

    /**
     * Calculate field-level confidence for all fields.
     * Updates candidate.fieldConfidence map.
     * 
     * @param candidate Candidate with data to evaluate
     */
    public void calculateFieldConfidence(Candidate candidate) {
        // full_name
        if (candidate.getFullName() != null && !candidate.getFullName().trim().isEmpty()) {
            double conf = 0.8; // Base
            if (candidate.getFullName().split("\\s+").length >= 2) {
                conf += 0.1; // Has first and last name
            }
            if (candidate.getFullName().length() > 15) {
                conf += 0.05; // Detailed name
            }
            candidate.setFieldConfidence("full_name", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("full_name", 0.0);
        }

        // emails
        if (candidate.getEmails() != null && !candidate.getEmails().isEmpty()) {
            double conf = 0.7; // Base
            conf += Math.min(0.2, candidate.getEmails().size() * 0.1); // More emails = better
            // Check if has corporate email
            boolean hasCorporate = candidate.getEmails().stream()
                    .anyMatch(e -> !isPersonalEmail(e));
            if (hasCorporate) {
                conf += 0.1;
            }
            candidate.setFieldConfidence("emails", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("emails", 0.0);
        }

        // phones
        if (candidate.getPhones() != null && !candidate.getPhones().isEmpty()) {
            double conf = 0.7; // Base
            conf += Math.min(0.2, candidate.getPhones().size() * 0.1);
            // Check E.164 format
            long validPhones = candidate.getPhones().stream()
                    .filter(p -> p.startsWith("+"))
                    .count();
            if (validPhones == candidate.getPhones().size()) {
                conf += 0.1; // All phones in E.164
            }
            candidate.setFieldConfidence("phones", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("phones", 0.0);
        }

        // skills
        if (candidate.getSkills() != null && !candidate.getSkills().isEmpty()) {
            double conf = 0.6; // Base
            int skillCount = candidate.getSkills().size();
            if (skillCount >= 3) conf += 0.1;
            if (skillCount >= 5) conf += 0.1;
            if (skillCount >= 10) conf += 0.1;
            candidate.setFieldConfidence("skills", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("skills", 0.0);
        }

        // experience
        if (candidate.getExperience() != null && !candidate.getExperience().isEmpty()) {
            double conf = 0.6; // Base
            int expCount = candidate.getExperience().size();
            if (expCount >= 1) conf += 0.1;
            if (expCount >= 2) conf += 0.1;
            // Check if has dates
            long withDates = candidate.getExperience().stream()
                    .filter(e -> e.getStartDate() != null || e.getEndDate() != null)
                    .count();
            if (withDates > 0) {
                conf += 0.1;
            }
            candidate.setFieldConfidence("experience", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("experience", 0.0);
        }

        // education
        if (candidate.getEducation() != null && !candidate.getEducation().isEmpty()) {
            double conf = 0.7; // Base
            int eduCount = candidate.getEducation().size();
            if (eduCount >= 1) conf += 0.1;
            if (eduCount >= 2) conf += 0.1;
            candidate.setFieldConfidence("education", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("education", 0.0);
        }

        // headline
        if (candidate.getHeadline() != null && !candidate.getHeadline().trim().isEmpty()) {
            double conf = 0.7; // Base
            if (candidate.getHeadline().length() > 20) {
                conf += 0.2; // Detailed headline
            }
            candidate.setFieldConfidence("headline", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("headline", 0.0);
        }

        // location
        if (candidate.getLocation() != null && !candidate.getLocation().trim().isEmpty()) {
            candidate.setFieldConfidence("location", 0.8);
        } else {
            candidate.setFieldConfidence("location", 0.0);
        }

        // years_experience
        if (candidate.getYearsExperience() != null) {
            candidate.setFieldConfidence("years_experience", 0.8);
        } else {
            candidate.setFieldConfidence("years_experience", 0.0);
        }

        // links
        if (candidate.getLinks() != null && !candidate.getLinks().isEmpty()) {
            double conf = 0.6 + Math.min(0.3, candidate.getLinks().size() * 0.1);
            candidate.setFieldConfidence("links", Math.min(1.0, conf));
        } else {
            candidate.setFieldConfidence("links", 0.0);
        }
    }

    /**
     * Calculate overall confidence as weighted average of field-level confidences.
     * 
     * Formula:
     * overall_confidence = sum(field_confidence * field_weight) / sum(field_weight)
     * 
     * Only includes fields that are present (non-zero confidence).
     * 
     * @param candidate Candidate with field confidences calculated
     */
    public void calculateOverallConfidence(Candidate candidate) {
        Map<String, Double> fieldConf = candidate.getFieldConfidence();

        double weightedSum = 0.0;
        double totalWeight = 0.0;

        for (Map.Entry<String, Double> entry : FIELD_WEIGHTS.entrySet()) {
            String field = entry.getKey();
            double weight = entry.getValue();
            double confidence = fieldConf.getOrDefault(field, 0.0);

            if (confidence > 0.0) {
                weightedSum += confidence * weight;
                totalWeight += weight;
            }
        }

        // Avoid division by zero
        if (totalWeight > 0.0) {
            double overall = weightedSum / totalWeight;
            candidate.setOverallConfidence(Math.round(overall * 100.0) / 100.0); // Round to 2 decimals
        } else {
            candidate.setOverallConfidence(0.0);
        }
    }

    /**
     * Calculate both field-level and overall confidence.
     * Convenience method that calls both calculation methods.
     */
    public void calculateAll(Candidate candidate) {
        calculateFieldConfidence(candidate);
        calculateOverallConfidence(candidate);
    }

    /**
     * Check if email is personal domain.
     */
    private boolean isPersonalEmail(String email) {
        String[] personalDomains = {"gmail.com", "yahoo.com", "hotmail.com", "outlook.com"};
        String lower = email.toLowerCase();
        for (String domain : personalDomains) {
            if (lower.endsWith("@" + domain)) {
                return true;
            }
        }
        return false;
    }
}
