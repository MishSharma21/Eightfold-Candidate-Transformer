package com.candidate.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Canonical candidate model matching assignment schema exactly.
 * 
 * Required fields per assignment:
 * - candidate_id
 * - full_name
 * - emails[]
 * - phones[]
 * - location
 * - links
 * - headline
 * - years_experience
 * - skills[]
 * - experience[]
 * - education[]
 * - provenance[]
 * - overall_confidence
 * 
 * Also includes field-level confidence scores.
 */
public class Candidate {
    @JsonProperty("candidate_id")
    private String candidateId;
    
    @JsonProperty("full_name")
    private String fullName;
    
    private List<String> emails;
    private List<String> phones;
    private String location;
    private List<String> links;
    private String headline;
    
    @JsonProperty("years_experience")
    private Integer yearsExperience;
    
    private List<Skill> skills;
    private List<Experience> experience;
    private List<Education> education;
    private List<Provenance> provenance;
    
    @JsonProperty("overall_confidence")
    private double overallConfidence;
    
    // Field-level confidence scores
    @JsonProperty("field_confidence")
    private Map<String, Double> fieldConfidence;

    public Candidate() {
        this.emails = new ArrayList<>();
        this.phones = new ArrayList<>();
        this.skills = new ArrayList<>();
        this.experience = new ArrayList<>();
        this.education = new ArrayList<>();
        this.links = new ArrayList<>();
        this.provenance = new ArrayList<>();
        this.fieldConfidence = new HashMap<>();
        this.overallConfidence = 0.0;
    }

    // Getters and Setters
    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public List<String> getEmails() {
        return emails;
    }

    public void setEmails(List<String> emails) {
        this.emails = emails;
    }

    public List<String> getPhones() {
        return phones;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<String> getLinks() {
        return links;
    }

    public void setLinks(List<String> links) {
        this.links = links;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(Integer yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }

    public List<Experience> getExperience() {
        return experience;
    }

    public void setExperience(List<Experience> experience) {
        this.experience = experience;
    }

    public List<Education> getEducation() {
        return education;
    }

    public void setEducation(List<Education> education) {
        this.education = education;
    }

    public List<Provenance> getProvenance() {
        return provenance;
    }

    public void setProvenance(List<Provenance> provenance) {
        this.provenance = provenance;
    }

    public double getOverallConfidence() {
        return overallConfidence;
    }

    public void setOverallConfidence(double overallConfidence) {
        this.overallConfidence = overallConfidence;
    }

    public Map<String, Double> getFieldConfidence() {
        return fieldConfidence;
    }

    public void setFieldConfidence(Map<String, Double> fieldConfidence) {
        this.fieldConfidence = fieldConfidence;
    }

    /**
     * Add provenance tracking for a field.
     * Automatically called when setting field values from parsers.
     */
    public void addProvenance(String field, String source, String method) {
        this.provenance.add(new Provenance(field, source, method));
    }

    /**
     * Set field-level confidence score.
     * Used to track confidence per field for weighted overall calculation.
     */
    public void setFieldConfidence(String field, double confidence) {
        this.fieldConfidence.put(field, confidence);
    }

    @Override
    public String toString() {
        return "Candidate{" +
                "candidateId='" + candidateId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", emails=" + emails +
                ", phones=" + phones +
                ", location='" + location + '\'' +
                ", headline='" + headline + '\'' +
                ", yearsExperience=" + yearsExperience +
                ", skills=" + skills +
                ", experience=" + experience +
                ", education=" + education +
                ", links=" + links +
                ", overallConfidence=" + overallConfidence +
                ", provenance=" + provenance +
                '}';
    }
}
