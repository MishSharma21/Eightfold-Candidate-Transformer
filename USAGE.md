# How to Run CandidateTransformer

## Step-by-Step Guide

### 1. Verify Prerequisites
Make sure you have Java and Maven installed:
```bash
mvn --version
java --version
```

### 2. Compile the Project
```bash
mvn clean compile
```

### 3. Run with Different Options

#### Option A: CSV Only
```bash
mvn exec:java "-Dexec.mainClass=com.candidate.Main" "-Dexec.args=example-candidates.csv"
```

**Output**: Processes the first candidate from CSV and outputs to `candidate.json`

#### Option B: CSV + Resume PDF
```bash
mvn exec:java "-Dexec.mainClass=com.candidate.Main" "-Dexec.args=example-candidates.csv resume.pdf"
```

**Output**: Merges data from CSV and Resume, with Resume taking priority for detailed fields

#### Option C: With Custom Configuration
```bash
mvn exec:java "-Dexec.mainClass=com.candidate.Main" "-Dexec.args=example-candidates.csv resume.pdf example-config.json"
```

**Output**: Applies configuration to output only specific fields

### 4. Check the Output

The output is saved to `candidate.json` in the project root directory.

View it:
```bash
type candidate.json
```

### Example Output

```json
{
  "name" : "John",
  "emails" : [ "john@gmail.com" ],
  "phones" : [ "9876543210" ],
  "experience" : [ {
    "company" : "Google"
  } ],
  "confidence" : 0.675,
  "provenance" : [ {
    "field" : "name",
    "source" : "CSV",
    "method" : "Direct"
  } ]
}
```

### Sample CSV Format

Create a file called `candidates.csv`:
```csv
Name,Email,Phone,Company
John,john@gmail.com,9876543210,Google
Jane Smith,jane.smith@email.com,5551234567,Microsoft
```

### Sample Config Format

Create a file called `config.json`:
```json
{
  "fields": ["name", "skills", "confidence"],
  "mappings": {
    "primaryEmail": "emails[0]",
    "primaryPhone": "phones[0]"
  }
}
```

### Troubleshooting

**Issue**: "Cannot find symbol" error
- **Solution**: Make sure you compiled with `mvn clean compile`

**Issue**: "File not found"
- **Solution**: Make sure the CSV or PDF file exists in the project directory

**Issue**: Phone number format
- **Solution**: The normalizer automatically adds +91 for 10-digit numbers

### What Happens Internally?

1. **Read CSV**: Extracts Name, Email, Phone, Company
2. **Read PDF** (if provided): Extracts text using PDFBox and parses with regex
3. **Normalize**: Standardizes phone numbers, skills, dates
4. **Merge**: Combines data (Resume > CSV priority)
5. **Calculate Confidence**: Based on sources and completeness
6. **Validate**: Checks email/phone formats
7. **Project**: Applies config (if provided)
8. **Output**: Generates JSON file

### Data Priority Rules

When merging CSV and Resume:
- **Name**: Resume preferred (more complete)
- **Emails/Phones**: Union of both (no duplicates)
- **Skills**: Union with normalization (JS → JavaScript)
- **Experience**: Resume preferred, fallback to CSV
- **Education**: From Resume only

### Confidence Scores

- **CSV + Resume**: 1.0 × completeness
- **Resume only**: 0.8 × completeness
- **CSV only**: 0.9 × completeness
- **Completeness**: (filled fields / total fields)

### Next Steps

1. Add your own CSV files
2. Add PDF resumes
3. Customize the configuration
4. Extend the skill list in `PdfParser.java`
5. Add more normalization rules
