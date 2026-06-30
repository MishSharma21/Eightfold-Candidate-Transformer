package com.candidate.service;

import com.candidate.model.Candidate;
import com.candidate.model.Skill;
import com.candidate.normalizer.PhoneNormalizer;
import com.candidate.normalizer.SkillNormalizer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DEPRECATED: Use EnhancedMergeService instead.
 * Kept for backwards compatibility only.
 */
@Deprecated
public class MergeService {

    private final PhoneNormalizer phoneNormalizer;
    private final SkillNormalizer skillNormalizer;

    public MergeService() {
        this.phoneNormalizer = new PhoneNormalizer();
        this.skillNormalizer = new SkillNormalizer();
    }

    public Candidate merge(Candidate csvCandidate, Candidate resumeCandidate) {
        Candidate merged = new Candidate();

        // Merge Name: Resume name is usually more complete
        merged.setFullName(chooseBetterValue(
                csvCandidate.getFullName(),
                resumeCandidate.getFullName(),
                true // prefer resume
        ));

        // Merge Emails: Union of both
        merged.setEmails(mergeUnique(csvCandidate.getEmails(), resumeCandidate.getEmails()));

        // Merge Phones: Normalize and union
        merged.setPhones(mergeAndNormalizePhones(
                csvCandidate.getPhones(),
                resumeCandidate.getPhones()
        ));

        // Merge Skills: Normalize and union
        merged.setSkills(mergeAndNormalizeSkills(
                csvCandidate.getSkills(),
                resumeCandidate.getSkills()
        ));

        // Merge Experience: Prefer resume, fallback to CSV
        if (!resumeCandidate.getExperience().isEmpty()) {
            merged.setExperience(resumeCandidate.getExperience());
        } else {
            merged.setExperience(csvCandidate.getExperience());
        }

        // Merge Education: Resume usually has this
        merged.setEducation(resumeCandidate.getEducation());

        // Merge Headline: Resume
        merged.setHeadline(resumeCandidate.getHeadline());

        // Merge Links: Resume
        merged.setLinks(resumeCandidate.getLinks());

        // Merge Provenance
        merged.getProvenance().addAll(csvCandidate.getProvenance());
        merged.getProvenance().addAll(resumeCandidate.getProvenance());

        return merged;
    }

    private String chooseBetterValue(String csvValue, String resumeValue, boolean preferResume) {
        if (resumeValue != null && !resumeValue.trim().isEmpty()) {
            return resumeValue;
        }
        if (csvValue != null && !csvValue.trim().isEmpty()) {
            return csvValue;
        }
        return null;
    }

    private List<String> mergeUnique(List<String> list1, List<String> list2) {
        Set<String> uniqueSet = new HashSet<>();
        if (list1 != null) {
            uniqueSet.addAll(list1);
        }
        if (list2 != null) {
            uniqueSet.addAll(list2);
        }
        return new ArrayList<>(uniqueSet);
    }

    private List<String> mergeAndNormalizePhones(List<String> phones1, List<String> phones2) {
        Set<String> normalizedPhones = new HashSet<>();

        if (phones1 != null) {
            for (String phone : phones1) {
                normalizedPhones.add(phoneNormalizer.normalize(phone));
            }
        }

        if (phones2 != null) {
            for (String phone : phones2) {
                normalizedPhones.add(phoneNormalizer.normalize(phone));
            }
        }

        return new ArrayList<>(normalizedPhones);
    }

    private List<Skill> mergeAndNormalizeSkills(List<Skill> skills1, List<Skill> skills2) {
        Set<String> normalizedSkillNames = new HashSet<>();
        List<Skill> mergedSkills = new ArrayList<>();

        if (skills1 != null) {
            for (Skill skill : skills1) {
                String normalized = skillNormalizer.normalize(skill.getName());
                if (normalizedSkillNames.add(normalized)) {
                    mergedSkills.add(new Skill(normalized));
                }
            }
        }

        if (skills2 != null) {
            for (Skill skill : skills2) {
                String normalized = skillNormalizer.normalize(skill.getName());
                if (normalizedSkillNames.add(normalized)) {
                    mergedSkills.add(new Skill(normalized));
                }
            }
        }

        return mergedSkills;
    }
}
