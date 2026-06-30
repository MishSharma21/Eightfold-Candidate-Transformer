package com.candidate;

import com.candidate.config.ProjectionConfig;
import com.candidate.model.Candidate;
import com.candidate.model.Experience;
import com.candidate.model.Skill;
import com.candidate.normalizer.PhoneNormalizer;
import com.candidate.normalizer.SkillNormalizer;
import com.candidate.service.EnhancedConfidenceService;
import com.candidate.service.EnhancedMergeService;
import com.candidate.service.EnhancedProjectionService;
import com.candidate.service.EnhancedValidationService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentRequirementsTest {

    @Test
    void phoneNormalizerShouldConvertToE164() {
        PhoneNormalizer normalizer = new PhoneNormalizer("US");
        assertEquals("+15551234567", normalizer.normalize("(555) 123-4567"));
        assertEquals("+19876543210", normalizer.normalize("9876543210"));
    }

    @Test
    void skillNormalizerShouldCanonicalizeCommonVariations() {
        SkillNormalizer normalizer = new SkillNormalizer();
        assertEquals("Java", normalizer.normalize("Java SE"));
        assertEquals("Java", normalizer.normalize("java programming"));
        assertEquals("JavaScript", normalizer.normalize("JS"));
    }

    @Test
    void mergeServiceShouldDeduplicateAndPreferRicherData() {
        Candidate csv = new Candidate();
        csv.setFullName("John");
        csv.setEmails(List.of("john@gmail.com"));
        csv.setPhones(List.of("9876543210"));
        csv.setSkills(List.of(new Skill("Java")));
        Experience csvExperience = new Experience();
        csvExperience.setCompany("Google");
        csv.setExperience(List.of(csvExperience));

        Candidate resume = new Candidate();
        resume.setFullName("John Smith");
        resume.setEmails(List.of("john@company.com", "john@gmail.com"));
        resume.setPhones(List.of("+1 555 123 4567"));
        resume.setSkills(List.of(new Skill("JS"), new Skill("Spring")));
        Experience resumeExperience = new Experience();
        resumeExperience.setCompany("Microsoft");
        resume.setExperience(List.of(resumeExperience));

        EnhancedMergeService mergeService = new EnhancedMergeService();
        Candidate merged = mergeService.merge(csv, resume);

        assertEquals("John Smith", merged.getFullName());
        assertTrue(merged.getEmails().contains("john@gmail.com"));
        assertTrue(merged.getEmails().contains("john@company.com"));
        assertTrue(merged.getPhones().contains("+15551234567"));
        assertTrue(merged.getSkills().stream().anyMatch(skill -> "JavaScript".equals(skill.getName())));
        assertTrue(merged.getSkills().stream().anyMatch(skill -> "Spring".equals(skill.getName())));
        assertEquals(2, merged.getExperience().size());
    }

    @Test
    void projectionServiceShouldSupportConfiguredFieldMapping() throws Exception {
        Candidate candidate = new Candidate();
        candidate.setFullName("Jane Doe");
        candidate.setEmails(List.of("jane@example.com"));
        candidate.setPhones(List.of("+15551234567"));

        ProjectionConfig config = new ProjectionConfig();
        ProjectionConfig.FieldConfig primaryEmail = new ProjectionConfig.FieldConfig();
        primaryEmail.setPath("primary_email");
        primaryEmail.setFrom("emails[0]");
        primaryEmail.setRequired(true);
        config.setFields(List.of(primaryEmail));
        config.setIncludeConfidence(true);
        config.setIncludeProvenance(true);

        EnhancedProjectionService projectionService = new EnhancedProjectionService();
        var result = projectionService.project(candidate, config);

        assertEquals("jane@example.com", result.get("primary_email").asText());
        assertTrue(result.has("overall_confidence"));
        assertTrue(result.has("provenance"));
    }

    @Test
    void validationServiceShouldReportInvalidData() {
        Candidate candidate = new Candidate();
        candidate.setFullName(" ");
        candidate.setEmails(List.of("not-an-email"));
        candidate.setPhones(List.of("123"));

        EnhancedValidationService validationService = new EnhancedValidationService();
        EnhancedValidationService.ValidationResult result = validationService.validate(candidate);

        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("full_name")));
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("email")));
    }

    @Test
    void confidenceServiceShouldCalculateOverallConfidenceDeterministically() {
        Candidate candidate = new Candidate();
        candidate.setFullName("Jane Doe");
        candidate.setEmails(List.of("jane@example.com"));
        candidate.setPhones(List.of("+15551234567"));
        candidate.setSkills(List.of(new Skill("Java"), new Skill("Spring")));
        candidate.setExperience(List.of(new Experience("Microsoft", "Engineer")));
        candidate.setHeadline("Experienced engineer");

        EnhancedConfidenceService confidenceService = new EnhancedConfidenceService();
        confidenceService.calculateAll(candidate);

        assertTrue(candidate.getOverallConfidence() > 0.0);
        assertTrue(candidate.getFieldConfidence().containsKey("full_name"));
        assertTrue(candidate.getFieldConfidence().containsKey("emails"));
    }
}
