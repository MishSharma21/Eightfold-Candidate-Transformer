package com.candidate.parser;

import com.candidate.model.Candidate;
import com.candidate.model.Experience;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV Parser with error handling.
 * 
 * Requirement: Gracefully handle missing files, malformed files, empty files, invalid records.
 * Requirement: Never crash.
 * 
 * Design Decision:
 * - Returns empty list on file not found (not exception)
 * - Skips malformed records, continues parsing
 * - Logs errors but never crashes
 */
public class CsvParser {

    /**
     * Parse CSV file into list of candidates.
     * 
     * Handles:
     * - Missing file: returns empty list
     * - Malformed CSV: skips bad records
     * - Empty file: returns empty list
     * - Invalid records: skips and continues
     * 
     * @param filePath Path to CSV file
     * @return List of candidates (empty if file invalid/missing)
     */
    public List<Candidate> parse(String filePath) {
        List<Candidate> candidates = new ArrayList<>();

        // Check file exists
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("CSV file not found: " + filePath);
            return candidates; // Return empty list, don't crash
        }

        if (!file.canRead()) {
            System.err.println("CSV file not readable: " + filePath);
            return candidates;
        }

        try (Reader reader = new FileReader(file)) {
            Iterable<CSVRecord> records = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreEmptyLines(true)
                    .withTrim()
                    .parse(reader);

            int recordNum = 0;
            for (CSVRecord record : records) {
                recordNum++;
                try {
                    Candidate candidate = parseCsvRecord(record);
                    if (candidate != null) {
                        candidates.add(candidate);
                    }
                } catch (Exception e) {
                    // Skip bad record, continue parsing
                    System.err.println("Skipping invalid CSV record " + recordNum + ": " + e.getMessage());
                }
            }

            if (candidates.isEmpty()) {
                System.err.println("Warning: No valid candidates found in CSV: " + filePath);
            }

        } catch (Exception e) {
            System.err.println("Error parsing CSV file " + filePath + ": " + e.getMessage());
            // Return whatever we parsed so far (could be empty)
        }

        return candidates;
    }

    /**
     * Parse single CSV record into Candidate.
     * Returns null if record is invalid/empty.
     */
    private Candidate parseCsvRecord(CSVRecord record) {
        Candidate candidate = new Candidate();
        boolean hasAnyData = false;

        // Name -> full_name
        if (record.isMapped("Name") && !record.get("Name").trim().isEmpty()) {
            candidate.setFullName(record.get("Name").trim());
            candidate.addProvenance("full_name", "CSV", "Direct");
            hasAnyData = true;
        }

        // Email -> emails[]
        if (record.isMapped("Email") && !record.get("Email").trim().isEmpty()) {
            candidate.getEmails().add(record.get("Email").trim().toLowerCase());
            candidate.addProvenance("emails", "CSV", "Direct");
            candidate.setFieldConfidence("emails", 0.9);
            hasAnyData = true;
        }

        // Phone -> phones[]
        if (record.isMapped("Phone") && !record.get("Phone").trim().isEmpty()) {
            candidate.getPhones().add(record.get("Phone").trim());
            candidate.addProvenance("phones", "CSV", "Direct");
            candidate.setFieldConfidence("phones", 0.9);
            hasAnyData = true;
        }

        // Company -> experience[]
        if (record.isMapped("Company") && !record.get("Company").trim().isEmpty()) {
            Experience exp = new Experience();
            exp.setCompany(record.get("Company").trim());
            candidate.getExperience().add(exp);
            candidate.addProvenance("experience", "CSV", "Direct");
            candidate.setFieldConfidence("experience", 0.9);
            hasAnyData = true;
        }

        // Location (optional)
        if (record.isMapped("Location") && !record.get("Location").trim().isEmpty()) {
            candidate.setLocation(record.get("Location").trim());
            candidate.addProvenance("location", "CSV", "Direct");
            candidate.setFieldConfidence("location", 0.9);
            hasAnyData = true;
        }

        // Headline (optional)
        if (record.isMapped("Headline") && !record.get("Headline").trim().isEmpty()) {
            candidate.setHeadline(record.get("Headline").trim());
            candidate.addProvenance("headline", "CSV", "Direct");
            candidate.setFieldConfidence("headline", 0.9);
            hasAnyData = true;
        }

        // Years Experience (optional)
        if (record.isMapped("YearsExperience") && !record.get("YearsExperience").trim().isEmpty()) {
            try {
                int years = Integer.parseInt(record.get("YearsExperience").trim());
                candidate.setYearsExperience(years);
                candidate.addProvenance("years_experience", "CSV", "Direct");
                candidate.setFieldConfidence("years_experience", 0.9);
                hasAnyData = true;
            } catch (NumberFormatException e) {
                // Skip invalid years
            }
        }

        // Return null if record has no valid data
        return hasAnyData ? candidate : null;
    }
}
