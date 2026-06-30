# CandidateTransformer

This project implements the Multi-Source Candidate Data Transformer assignment using the existing Maven structure and service-oriented design. It reads recruiter data from CSV, parses resume data from PDF, normalizes and merges the records, tracks provenance, calculates deterministic confidence, validates the result, and supports configurable projection output.

## Architecture

The implementation follows a simple pipeline:

1. Parse structured input from CSV
2. Parse unstructured input from PDF resume
3. Normalize phones, emails, skills, dates, and countries
4. Merge the two sources with deterministic merge policies
5. Track provenance for each field
6. Calculate field-level and overall confidence
7. Validate the canonical candidate model
8. Project the result using runtime configuration if requested

## Folder Structure

```text
Eightfold/
├── src/main/java/com/candidate/
│   ├── config/
│   │   └── ProjectionConfig.java
│   ├── model/
│   │   ├── Candidate.java
│   │   ├── Skill.java
│   │   ├── Experience.java
│   │   ├── Education.java
│   │   └── Provenance.java
│   ├── normalizer/
│   │   ├── PhoneNormalizer.java
│   │   ├── SkillNormalizer.java
│   │   ├── DateNormalizer.java
│   │   └── CountryNormalizer.java
│   ├── parser/
│   │   ├── CsvParser.java
│   │   └── PdfParser.java
│   ├── service/
│   │   ├── EnhancedMergeService.java
│   │   ├── EnhancedConfidenceService.java
│   │   ├── EnhancedProjectionService.java
│   │   ├── EnhancedValidationService.java
│   │   ├── ConfidenceService.java
│   │   ├── MergeService.java
│   │   ├── ValidationService.java
│   │   ├── ProvenanceService.java
│   │   └── ProjectionService.java
│   └── Main.java
├── src/test/java/com/candidate/
│   ├── MainTest.java
│   └── AssignmentRequirementsTest.java
├── pom.xml
└── README.md
```

## Pipeline

- CSV parser reads structured recruiter data and creates a candidate object.
- PDF parser reads text from a resume PDF and extracts names, emails, phones, skills, and headline heuristically.
- Normalizers standardize values to canonical formats.
- Merge service combines the two candidate objects without overwriting fields blindly.
- Provenance service records how each field was derived.
- Confidence service computes field-level and overall confidence deterministically.
- Validation service checks required fields, email/phone formats, dates, and country codes.
- Projection service supports runtime output shaping through config JSON.

## Design Decisions

- The canonical model in [src/main/java/com/candidate/model/Candidate.java](src/main/java/com/candidate/model/Candidate.java) matches the assignment schema exactly.
- Merge behavior is deterministic and documented in comments in [src/main/java/com/candidate/service/EnhancedMergeService.java](src/main/java/com/candidate/service/EnhancedMergeService.java).
- Provenance is tracked automatically during merge and projection steps via [src/main/java/com/candidate/service/ProvenanceService.java](src/main/java/com/candidate/service/ProvenanceService.java).
- Confidence is calculated using weighted field scores in [src/main/java/com/candidate/service/EnhancedConfidenceService.java](src/main/java/com/candidate/service/EnhancedConfidenceService.java).
- Projection config is implemented to support fields, from, path, type, normalize, required, include_confidence, include_provenance, and on_missing in [src/main/java/com/candidate/config/ProjectionConfig.java](src/main/java/com/candidate/config/ProjectionConfig.java).

## How to Run

Build the project:

```bash
mvn clean install
```
Expected build output:
BUILD SUCCESS

Run the CLI with a CSV file:

```bash
java -jar target/candidate-transformer.jar example-candidates.csv
```
The transformed candidate is written to:
candidate.json

Run with a CSV and resume PDF:

```bash
java -jar target/candidate-transformer.jar example-candidates.csv sample-resume.pdf
```

Run with a CSV, PDF, and config:

```bash
java -jar target/candidate-transformer.jar example-candidates.csv sample-resume.pdf example-config.json
```

## Sample Config

```json
{
  "fields": [
    {
      "path": "primary_email",
      "from": "emails[0]",
      "type": "string",
      "required": true
    },
    {
      "path": "phone",
      "from": "phones[0]",
      "normalize": "E164"
    }
  ],
  "include_confidence": true,
  "include_provenance": true,
  "on_missing": "null"
}
```

## Sample Output

```json
{
  "full_name": "John Smith",
  "overall_confidence": 0.83,
  "primaryEmail": "john@gmail.com",
  "primaryPhone": "+19876543210"
}
```

## Assumptions and Limitations

- PDF parsing is heuristic-based and relies on regex and text extraction rather than full NLP.
- The CLI currently processes the first valid candidate from the CSV and merges it with the parsed resume.
- Some normalization behavior depends on the provided input format and may require additional patterns for very unusual data.
- The included sample PDF is intentionally minimal and may produce non-fatal Apache PDFBox parsing warnings. These warnings do not affect successful execution or candidate extraction.

## Tests

The project includes JUnit coverage for:

- phone normalization
- skill normalization
- merge policy behavior
- configurable projection
- validation
- confidence calculation

## Run all tests using:
- mvn test

Expected Output: 
Tests run: 7
Failures: 0
Errors: 0

BUILD SUCCESS

## Requirements

- Java 17 or later
- Maven 3.9+