package com.candidate.parser;

import com.candidate.model.Candidate;
import com.candidate.model.Skill;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PDF Parser with robust error handling.
 * 
 * Requirement: Gracefully handle missing files, malformed files, empty files.
 * Requirement: Never crash.
 * 
 * Design Decision:
 * - Returns empty candidate on file not found
 * - Returns partially populated candidate on parse errors
 * - Uses regex for unstructured data extraction
 * - Never throws exceptions to caller
 */
public class PdfParser {

    // Common skills list for extraction
    private static final List<String> KNOWN_SKILLS = Arrays.asList(
            "Java", "Python", "JavaScript", "TypeScript", "C++", "C#", "Go", "Rust",
            "Spring", "React", "Angular", "Vue", "Node.js", "Express",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP",
            "SQL", "MongoDB", "PostgreSQL", "MySQL", "Redis",
            "Git", "Jenkins", "Maven", "Gradle", "REST", "GraphQL",
            "Machine Learning", "AI", "Data Science", "Hadoop", "Spark",
            "TensorFlow", "PyTorch", "Pandas", "NumPy", "Scala", "Ruby",
            "PHP", "Swift", "Kotlin", "Flutter", "Django", "Flask"
    );

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "\\b\\d{10}\\b|\\b\\d{3}[-.]\\d{3}[-.]\\d{4}\\b|\\+\\d{1,3}[\\s.-]?\\d{10,}\\b"
    );

    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=]+",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Parse PDF resume file into Candidate.
     * 
     * Handles:
     * - Missing file: returns empty candidate
     * - Corrupted PDF: returns partially populated candidate
     * - Empty PDF: returns empty candidate
     * 
     * @param filePath Path to PDF file
     * @return Candidate (may be partially populated)
     */
    public Candidate parse(String filePath) {
        Candidate candidate = new Candidate();

        // Check file exists
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("Resume PDF not found: " + filePath);
            return candidate; // Return empty candidate, don't crash
        }

        if (!file.canRead()) {
            System.err.println("Resume PDF not readable: " + filePath);
            return candidate;
        }

        try {
            // Extract text from PDF
            String text = extractText(file);

            if (text == null || text.trim().isEmpty()) {
                System.err.println("Warning: Empty or unreadable PDF: " + filePath);
                return candidate;
            }

            // Extract all fields (each method handles its own errors)
            extractName(candidate, text);
            extractEmails(candidate, text);
            extractPhones(candidate, text);
            extractSkills(candidate, text);
            extractLinks(candidate, text);
            extractHeadline(candidate, text);

        } catch (Exception e) {
            System.err.println("Error parsing PDF " + filePath + ": " + e.getMessage());
            // Return whatever we extracted so far
        }

        return candidate;
    }

    /**
     * Extract text from PDF.
     * Returns null if extraction fails.
     */
    private String extractText(File file) {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (Exception e) {
            System.err.println("Failed to extract text from PDF: " + e.getMessage());
            return null;
        }
    }

    /**
     * Extract name from PDF text.
     * Assumes first meaningful line is the name.
     */
    private void extractName(Candidate candidate, String text) {
        try {
            String[] lines = text.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty() && line.length() > 2 && line.length() < 100) {
                    // Skip common headers
                    String lower = line.toLowerCase();
                    if (!lower.contains("resume") && 
                        !lower.contains("curriculum") &&
                        !lower.contains("cv") &&
                        !lower.startsWith("page ") &&
                        !lower.matches("\\d+")) {
                        
                        // Likely the name - should have 2+ words
                        if (line.split("\\s+").length >= 2) {
                            candidate.setFullName(line);
                            candidate.addProvenance("full_name", "Resume", "FirstLine");
                            candidate.setFieldConfidence("full_name", 0.7);
                            return;
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Skip name extraction on error
        }
    }

    /**
     * Extract emails from PDF text using regex.
     */
    private void extractEmails(Candidate candidate, String text) {
        try {
            List<String> emails = new ArrayList<>();
            Matcher matcher = EMAIL_PATTERN.matcher(text);
            while (matcher.find()) {
                String email = matcher.group().toLowerCase();
                if (!emails.contains(email)) {
                    emails.add(email);
                }
            }

            if (!emails.isEmpty()) {
                candidate.setEmails(emails);
                candidate.addProvenance("emails", "Resume", "Regex");
                candidate.setFieldConfidence("emails", 0.8);
            }
        } catch (Exception e) {
            // Skip email extraction on error
        }
    }

    /**
     * Extract phone numbers from PDF text using regex.
     */
    private void extractPhones(Candidate candidate, String text) {
        try {
            List<String> phones = new ArrayList<>();
            Matcher matcher = PHONE_PATTERN.matcher(text);
            while (matcher.find()) {
                String phone = matcher.group().replaceAll("[^0-9+]", "");
                if (!phones.contains(phone) && phone.length() >= 10) {
                    phones.add(phone);
                }
            }

            if (!phones.isEmpty()) {
                candidate.setPhones(phones);
                candidate.addProvenance("phones", "Resume", "Regex");
                candidate.setFieldConfidence("phones", 0.8);
            }
        } catch (Exception e) {
            // Skip phone extraction on error
        }
    }

    /**
     * Extract skills using keyword matching.
     */
    private void extractSkills(Candidate candidate, String text) {
        try {
            List<Skill> skills = new ArrayList<>();
            String textLower = text.toLowerCase();

            for (String skillName : KNOWN_SKILLS) {
                if (textLower.contains(skillName.toLowerCase())) {
                    skills.add(new Skill(skillName));
                }
            }

            if (!skills.isEmpty()) {
                candidate.setSkills(skills);
                candidate.addProvenance("skills", "Resume", "KeywordMatching");
                candidate.setFieldConfidence("skills", 0.7);
            }
        } catch (Exception e) {
            // Skip skill extraction on error
        }
    }

    /**
     * Extract URLs/links from PDF text.
     */
    private void extractLinks(Candidate candidate, String text) {
        try {
            List<String> links = new ArrayList<>();
            Matcher matcher = URL_PATTERN.matcher(text);
            while (matcher.find()) {
                String url = matcher.group();
                if (!links.contains(url)) {
                    links.add(url);
                }
            }

            if (!links.isEmpty()) {
                candidate.setLinks(links);
                candidate.addProvenance("links", "Resume", "Regex");
                candidate.setFieldConfidence("links", 0.8);
            }
        } catch (Exception e) {
            // Skip link extraction on error
        }
    }

    /**
     * Extract headline from PDF.
     * Looks for common headline patterns like "Software Engineer", "Data Scientist", etc.
     */
    private void extractHeadline(Candidate candidate, String text) {
        try {
            // Look for common job titles
            String[] commonTitles = {
                "Software Engineer", "Senior Software Engineer", "Staff Engineer",
                "Data Scientist", "Data Analyst", "Machine Learning Engineer",
                "Product Manager", "Engineering Manager", "Technical Lead",
                "Full Stack Developer", "Frontend Developer", "Backend Developer",
                "DevOps Engineer", "Cloud Architect", "Solutions Architect"
            };

            String textLower = text.toLowerCase();
            for (String title : commonTitles) {
                if (textLower.contains(title.toLowerCase())) {
                    candidate.setHeadline(title);
                    candidate.addProvenance("headline", "Resume", "KeywordMatching");
                    candidate.setFieldConfidence("headline", 0.6);
                    return;
                }
            }
        } catch (Exception e) {
            // Skip headline extraction on error
        }
    }
}
