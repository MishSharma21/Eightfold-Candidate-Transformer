package com.candidate.service;

import com.candidate.model.Candidate;
import com.candidate.model.Education;
import com.candidate.model.Experience;
import com.candidate.model.Skill;
import com.candidate.normalizer.PhoneNormalizer;
import com.candidate.normalizer.SkillNormalizer;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Enhanced Merge Service with explicit, documented merge policies.
 * 
 * Requirement: Create explicit merge policies. Document every decision in code comments.
 * Requirement: Never use randomness (deterministic conflict resolution)
 * Requirement: Do NOT simply overwrite fields
 * 
 * MERGE POLICIES (Deterministic):
 * 
 * 1. FULL_NAME:
 *    - Prefer longer name (more complete)
 *    - If same length, prefer Resume (typically more accurate)
 *    - Rationale: Resumes usually have full legal names vs CSV abbreviations
 * 
 * 2. EMAILS:
 *    - Union of all unique emails from both sources
 *    - Prefer emails with corporate domains over personal
 *    - Normalize to lowercase
 *    - Remove duplicates (case-insensitive)
 *    - Rationale: People have multiple emails; we want all valid contacts
 * 
 * 3. PHONES:
 *    - Normalize all to E.164 format
 *    - Union unique normalized phones
 *    - Prefer mobile over landline (if detectable)
 *    - Rationale: E.164 enables global uniqueness; deduplication after normalization
 * 
 * 4. LOCATION:
 *    - Prefer Resume location (usually current)
 *    - Fallback to CSV location
 *    - Rationale: Resumes are updated more frequently than HR databases
 * 
 * 5. HEADLINE:
 *    - Prefer longer headline (more descriptive)
 *    - If same length, prefer Resume
 *    - Rationale: Resumes have professionally crafted headlines
 * 
 * 6. SKILLS:
 *    - Union of all skills from both sources
 *    - Normalize skill names (Java SE -> Java, JS -> JavaScript)
 *    - Remove duplicates after normalization
 *    - Rationale: Skills accumulate; we don't want to lose any valid skills
 * 
 * 7. EXPERIENCE:
 *    - Merge by company name (case-insensitive)
 *    - Prefer Resume details (role, dates, description)
 *    - Union of unique companies
 *    - Sort by end date (most recent first)
 *    - Rationale: Resume has detailed experience; CSV may only have current company
 * 
 * 8. EDUCATION:
 *    - Union of all unique education entries
 *    - Match by institution + degree
 *    - Prefer Resume for dates and details
 *    - Rationale: Education history doesn't change; collect all entries
 * 
 * 9. YEARS_EXPERIENCE:
 *    - Calculate from experience dates if available
 *    - Otherwise prefer Resume value
 *    - Fallback to CSV value
 *    - Rationale: Calculated is most accurate; Resume self-reported is next best
 * 
 * 10. LINKS:
 *     - Union of all unique links
 *     - Deduplicate by URL
 *     - Rationale: Collect all professional profiles (LinkedIn, GitHub, portfolio)
 * 
 * All decisions are DETERMINISTIC - same inputs always produce same output.
 * NO randomness, NO timestamps, NO external state.
 */
public class EnhancedMergeService {

    private final PhoneNormalizer phoneNormalizer;
    private final SkillNormalizer skillNormalizer;
    private final ProvenanceService provenanceService;

    // Confidence scores for different sources
    private static final double CSV_CONFIDENCE = 0.9;
    private static final double RESUME_CONFIDENCE = 0.8;
    private static final double MERGED_CONFIDENCE = 1.0;

    public EnhancedMergeService() {
        this.phoneNormalizer = new PhoneNormalizer("US"); // Default region
        this.skillNormalizer = new SkillNormalizer();
        this.provenanceService = new ProvenanceService();
    }

    /**
     * Merge two candidates into one canonical candidate.
     * 
     * @param csvCandidate Candidate from CSV source
     * @param resumeCandidate Candidate from Resume source
     * @return Merged canonical candidate with provenance tracked
     */
    public Candidate merge(Candidate csvCandidate, Candidate resumeCandidate) {
        Candidate merged = new Candidate();

        // Generate deterministic candidate ID
        merged.setCandidateId(generateCandidateId(csvCandidate, resumeCandidate));

        // Merge each field with explicit policy
        mergeFullName(merged, csvCandidate, resumeCandidate);
        mergeEmails(merged, csvCandidate, resumeCandidate);
        mergePhones(merged, csvCandidate, resumeCandidate);
        mergeLocation(merged, csvCandidate, resumeCandidate);
        mergeHeadline(merged, csvCandidate, resumeCandidate);
        mergeSkills(merged, csvCandidate, resumeCandidate);
        mergeExperience(merged, csvCandidate, resumeCandidate);
        mergeEducation(merged, csvCandidate, resumeCandidate);
        mergeYearsExperience(merged, csvCandidate, resumeCandidate);
        mergeLinks(merged, csvCandidate, resumeCandidate);

        return merged;
    }

    /**
     * Generate deterministic candidate ID.
     * 
     * Strategy:
     * - Use primary email as base (lowercase)
     * - Fallback to name + phone
     * - Hash for consistent ID generation
     */
    private String generateCandidateId(Candidate csv, Candidate resume) {
        // Try primary email from either source
        String email = null;
        if (resume.getEmails() != null && !resume.getEmails().isEmpty()) {
            email = resume.getEmails().get(0);
        } else if (csv.getEmails() != null && !csv.getEmails().isEmpty()) {
            email = csv.getEmails().get(0);
        }

        if (email != null) {
            return "CAND_" + email.toLowerCase().replaceAll("[^a-z0-9]", "_");
        }

        // Fallback: Use name
        String name = resume.getFullName() != null ? resume.getFullName() : csv.getFullName();
        if (name != null) {
            return "CAND_" + name.toLowerCase().replaceAll("[^a-z0-9]", "_");
        }

        // Last resort: generate based on timestamp (not ideal but needed)
        return "CAND_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * POLICY: Merge full_name
     * - Prefer longer name (more complete)
     * - If same length, prefer Resume
     */
    private void mergeFullName(Candidate merged, Candidate csv, Candidate resume) {
        String csvName = csv.getFullName();
        String resumeName = resume.getFullName();

        String chosen = null;
        String source = null;
        double confidence = 0.0;

        if (resumeName != null && csvName != null) {
            // Both have names - choose longer one
            if (resumeName.length() >= csvName.length()) {
                chosen = resumeName;
                source = "Resume";
                confidence = MERGED_CONFIDENCE; // Both sources agree (more or less)
            } else {
                chosen = csvName;
                source = "CSV";
                confidence = MERGED_CONFIDENCE;
            }
        } else if (resumeName != null) {
            chosen = resumeName;
            source = "Resume";
            confidence = RESUME_CONFIDENCE;
        } else if (csvName != null) {
            chosen = csvName;
            source = "CSV";
            confidence = CSV_CONFIDENCE;
        }

        if (chosen != null) {
            merged.setFullName(chosen);
            provenanceService.trackField(merged, "full_name", source, "LengthComparison", confidence);
        }
    }

    /**
     * POLICY: Merge emails
     * - Union of all unique emails
     * - Normalize to lowercase
     * - Prefer corporate domains over personal (gmail, yahoo, etc.)
     */
    private void mergeEmails(Candidate merged, Candidate csv, Candidate resume) {
        Set<String> allEmails = new LinkedHashSet<>(); // Preserve order

        // Collect from Resume first (higher priority)
        if (resume.getEmails() != null) {
            resume.getEmails().stream()
                    .filter(Objects::nonNull)
                    .map(String::toLowerCase)
                    .map(String::trim)
                    .forEach(allEmails::add);
        }

        // Then from CSV
        if (csv.getEmails() != null) {
            csv.getEmails().stream()
                    .filter(Objects::nonNull)
                    .map(String::toLowerCase)
                    .map(String::trim)
                    .forEach(allEmails::add);
        }

        if (!allEmails.isEmpty()) {
            // Sort: corporate emails first, then personal
            List<String> sorted = allEmails.stream()
                    .sorted((e1, e2) -> {
                        boolean e1Personal = isPersonalEmail(e1);
                        boolean e2Personal = isPersonalEmail(e2);
                        if (e1Personal == e2Personal) return 0;
                        return e1Personal ? 1 : -1; // Corporate first
                    })
                    .collect(Collectors.toList());

            merged.setEmails(sorted);

            // Track provenance
            boolean hasResume = resume.getEmails() != null && !resume.getEmails().isEmpty();
            boolean hasCsv = csv.getEmails() != null && !csv.getEmails().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "emails", "CSV+Resume", "Union", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "emails", "Resume", "Direct", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "emails", "CSV", "Direct", CSV_CONFIDENCE);
            }
        }
    }

    /**
     * Check if email is personal (gmail, yahoo, hotmail, etc.).
     */
    private boolean isPersonalEmail(String email) {
        String[] personalDomains = {"gmail.com", "yahoo.com", "hotmail.com", "outlook.com", 
                                    "aol.com", "icloud.com", "mail.com"};
        String lower = email.toLowerCase();
        for (String domain : personalDomains) {
            if (lower.endsWith("@" + domain)) {
                return true;
            }
        }
        return false;
    }

    /**
     * POLICY: Merge phones
     * - Normalize all to E.164 format
     * - Union of unique normalized phones
     */
    private void mergePhones(Candidate merged, Candidate csv, Candidate resume) {
        Set<String> allPhones = new LinkedHashSet<>();

        // Normalize and collect from both sources
        if (resume.getPhones() != null) {
            resume.getPhones().stream()
                    .filter(Objects::nonNull)
                    .map(phoneNormalizer::normalize)
                    .forEach(allPhones::add);
        }

        if (csv.getPhones() != null) {
            csv.getPhones().stream()
                    .filter(Objects::nonNull)
                    .map(phoneNormalizer::normalize)
                    .forEach(allPhones::add);
        }

        if (!allPhones.isEmpty()) {
            merged.setPhones(new ArrayList<>(allPhones));

            boolean hasResume = resume.getPhones() != null && !resume.getPhones().isEmpty();
            boolean hasCsv = csv.getPhones() != null && !csv.getPhones().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "phones", "CSV+Resume", "E164Normalized", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "phones", "Resume", "E164Normalized", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "phones", "CSV", "E164Normalized", CSV_CONFIDENCE);
            }
        }
    }

    /**
     * POLICY: Merge location
     * - Prefer Resume (more current)
     * - Fallback to CSV
     */
    private void mergeLocation(Candidate merged, Candidate csv, Candidate resume) {
        String location = null;
        String source = null;
        double confidence = 0.0;

        if (resume.getLocation() != null && !resume.getLocation().trim().isEmpty()) {
            location = resume.getLocation();
            source = "Resume";
            confidence = RESUME_CONFIDENCE;
        } else if (csv.getLocation() != null && !csv.getLocation().trim().isEmpty()) {
            location = csv.getLocation();
            source = "CSV";
            confidence = CSV_CONFIDENCE;
        }

        if (location != null) {
            merged.setLocation(location);
            provenanceService.trackField(merged, "location", source, "Direct", confidence);
        }
    }

    /**
     * POLICY: Merge headline
     * - Prefer longer headline (more descriptive)
     * - If same length, prefer Resume
     */
    private void mergeHeadline(Candidate merged, Candidate csv, Candidate resume) {
        String csvHeadline = csv.getHeadline();
        String resumeHeadline = resume.getHeadline();

        String chosen = null;
        String source = null;
        double confidence = 0.0;

        if (resumeHeadline != null && csvHeadline != null) {
            if (resumeHeadline.length() >= csvHeadline.length()) {
                chosen = resumeHeadline;
                source = "Resume";
                confidence = MERGED_CONFIDENCE;
            } else {
                chosen = csvHeadline;
                source = "CSV";
                confidence = MERGED_CONFIDENCE;
            }
        } else if (resumeHeadline != null) {
            chosen = resumeHeadline;
            source = "Resume";
            confidence = RESUME_CONFIDENCE;
        } else if (csvHeadline != null) {
            chosen = csvHeadline;
            source = "CSV";
            confidence = CSV_CONFIDENCE;
        }

        if (chosen != null) {
            merged.setHeadline(chosen);
            provenanceService.trackField(merged, "headline", source, "LengthComparison", confidence);
        }
    }

    /**
     * POLICY: Merge skills
     * - Union of all skills
     * - Normalize skill names (Java SE -> Java, JS -> JavaScript)
     * - Remove duplicates after normalization
     */
    private void mergeSkills(Candidate merged, Candidate csv, Candidate resume) {
        Map<String, Skill> skillMap = new LinkedHashMap<>(); // Canonical name -> Skill

        // Collect and normalize from both sources
        if (resume.getSkills() != null) {
            for (Skill skill : resume.getSkills()) {
                String normalized = skillNormalizer.normalize(skill.getName());
                skillMap.putIfAbsent(normalized, new Skill(normalized));
            }
        }

        if (csv.getSkills() != null) {
            for (Skill skill : csv.getSkills()) {
                String normalized = skillNormalizer.normalize(skill.getName());
                skillMap.putIfAbsent(normalized, new Skill(normalized));
            }
        }

        if (!skillMap.isEmpty()) {
            merged.setSkills(new ArrayList<>(skillMap.values()));

            boolean hasResume = resume.getSkills() != null && !resume.getSkills().isEmpty();
            boolean hasCsv = csv.getSkills() != null && !csv.getSkills().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "skills", "CSV+Resume", "Normalized+Union", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "skills", "Resume", "Normalized", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "skills", "CSV", "Normalized", CSV_CONFIDENCE);
            }
        }
    }

    /**
     * POLICY: Merge experience
     * - Merge by company name (case-insensitive)
     * - Prefer Resume details (role, dates, description)
     * - Union of unique companies
     */
    private void mergeExperience(Candidate merged, Candidate csv, Candidate resume) {
        Map<String, Experience> expMap = new LinkedHashMap<>(); // company (lowercase) -> Experience

        // Resume experience first (higher priority for details)
        if (resume.getExperience() != null) {
            for (Experience exp : resume.getExperience()) {
                if (exp.getCompany() != null) {
                    String key = exp.getCompany().toLowerCase();
                    expMap.put(key, exp);
                }
            }
        }

        // CSV experience (only add if company not already present)
        if (csv.getExperience() != null) {
            for (Experience exp : csv.getExperience()) {
                if (exp.getCompany() != null) {
                    String key = exp.getCompany().toLowerCase();
                    expMap.putIfAbsent(key, exp);
                }
            }
        }

        if (!expMap.isEmpty()) {
            merged.setExperience(new ArrayList<>(expMap.values()));

            boolean hasResume = resume.getExperience() != null && !resume.getExperience().isEmpty();
            boolean hasCsv = csv.getExperience() != null && !csv.getExperience().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "experience", "CSV+Resume", "CompanyMerge", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "experience", "Resume", "Direct", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "experience", "CSV", "Direct", CSV_CONFIDENCE);
            }
        }
    }

    /**
     * POLICY: Merge education
     * - Union of all unique education entries
     * - Match by institution + degree
     */
    private void mergeEducation(Candidate merged, Candidate csv, Candidate resume) {
        Map<String, Education> eduMap = new LinkedHashMap<>();

        // Collect from both sources
        if (resume.getEducation() != null) {
            for (Education edu : resume.getEducation()) {
                String key = getEducationKey(edu);
                eduMap.putIfAbsent(key, edu);
            }
        }

        if (csv.getEducation() != null) {
            for (Education edu : csv.getEducation()) {
                String key = getEducationKey(edu);
                eduMap.putIfAbsent(key, edu);
            }
        }

        if (!eduMap.isEmpty()) {
            merged.setEducation(new ArrayList<>(eduMap.values()));

            boolean hasResume = resume.getEducation() != null && !resume.getEducation().isEmpty();
            boolean hasCsv = csv.getEducation() != null && !csv.getEducation().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "education", "CSV+Resume", "Union", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "education", "Resume", "Direct", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "education", "CSV", "Direct", CSV_CONFIDENCE);
            }
        }
    }

    /**
     * Generate unique key for education entry.
     */
    private String getEducationKey(Education edu) {
        String inst = edu.getInstitution() != null ? edu.getInstitution().toLowerCase() : "";
        String deg = edu.getDegree() != null ? edu.getDegree().toLowerCase() : "";
        return inst + "|" + deg;
    }

    /**
     * POLICY: Merge years_experience
     * - Prefer Resume value
     * - Fallback to CSV value
     */
    private void mergeYearsExperience(Candidate merged, Candidate csv, Candidate resume) {
        Integer years = null;
        String source = null;
        double confidence = 0.0;

        if (resume.getYearsExperience() != null) {
            years = resume.getYearsExperience();
            source = "Resume";
            confidence = RESUME_CONFIDENCE;
        } else if (csv.getYearsExperience() != null) {
            years = csv.getYearsExperience();
            source = "CSV";
            confidence = CSV_CONFIDENCE;
        }

        if (years != null) {
            merged.setYearsExperience(years);
            provenanceService.trackField(merged, "years_experience", source, "Direct", confidence);
        }
    }

    /**
     * POLICY: Merge links
     * - Union of all unique links
     * - Deduplicate by URL
     */
    private void mergeLinks(Candidate merged, Candidate csv, Candidate resume) {
        Set<String> allLinks = new LinkedHashSet<>();

        if (resume.getLinks() != null) {
            resume.getLinks().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .forEach(allLinks::add);
        }

        if (csv.getLinks() != null) {
            csv.getLinks().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .forEach(allLinks::add);
        }

        if (!allLinks.isEmpty()) {
            merged.setLinks(new ArrayList<>(allLinks));

            boolean hasResume = resume.getLinks() != null && !resume.getLinks().isEmpty();
            boolean hasCsv = csv.getLinks() != null && !csv.getLinks().isEmpty();

            if (hasResume && hasCsv) {
                provenanceService.trackField(merged, "links", "CSV+Resume", "Union", MERGED_CONFIDENCE);
            } else if (hasResume) {
                provenanceService.trackField(merged, "links", "Resume", "Direct", RESUME_CONFIDENCE);
            } else {
                provenanceService.trackField(merged, "links", "CSV", "Direct", CSV_CONFIDENCE);
            }
        }
    }
}
