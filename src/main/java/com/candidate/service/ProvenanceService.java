package com.candidate.service;

import com.candidate.model.Candidate;

/**
 * Service for automatic provenance tracking.
 * 
 * Requirement: For EVERY output field store: field, source, method
 * 
 * This service centralizes provenance tracking logic to ensure
 * consistent tracking across all data transformations.
 * 
 * Design Decision:
 * - Separate service for Single Responsibility Principle
 * - Automatic tracking during merge operations
 * - Prevents duplicate provenance entries
 */
public class ProvenanceService {

    /**
     * Track field provenance and confidence.
     * 
     * @param candidate Target candidate
     * @param field Field name
     * @param source Source (e.g., "CSV", "Resume")
     * @param method Extraction method (e.g., "Direct", "Regex", "KeywordMatching")
     * @param confidence Confidence score for this field (0.0-1.0)
     */
    public void trackField(Candidate candidate, String field, String source, 
                          String method, double confidence) {
        // Add provenance entry
        candidate.addProvenance(field, source, method);
        
        // Set field-level confidence
        candidate.setFieldConfidence(field, confidence);
    }

    /**
     * Check if provenance already exists for a field from a specific source.
     * Prevents duplicate tracking.
     */
    public boolean hasProvenance(Candidate candidate, String field, String source) {
        return candidate.getProvenance().stream()
                .anyMatch(p -> p.getField().equals(field) && p.getSource().equals(source));
    }

    /**
     * Get confidence score for a specific field.
     * Returns 0.0 if not tracked.
     */
    public double getFieldConfidence(Candidate candidate, String field) {
        return candidate.getFieldConfidence().getOrDefault(field, 0.0);
    }
}
