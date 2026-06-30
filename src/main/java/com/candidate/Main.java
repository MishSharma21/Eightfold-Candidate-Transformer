package com.candidate;

import com.candidate.config.ProjectionConfig;
import com.candidate.model.Candidate;
import com.candidate.parser.CsvParser;
import com.candidate.parser.PdfParser;
import com.candidate.service.EnhancedConfidenceService;
import com.candidate.service.EnhancedMergeService;
import com.candidate.service.EnhancedProjectionService;
import com.candidate.service.ProjectionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static void main(String[] args) {
        if (args == null || args.length == 0 || args[0].trim().isEmpty()) {
            printUsage();
            return;
        }

        try {
            String csvPath = args[0];
            String pdfPath = null;
            String configPath = null;

            if (args.length > 1) {
                String secondArg = args[1];
                if (secondArg.toLowerCase().endsWith(".pdf")) {
                    pdfPath = secondArg;
                } else {
                    configPath = secondArg;
                }
            }

            if (args.length > 2) {
                String thirdArg = args[2];
                if (pdfPath == null && thirdArg.toLowerCase().endsWith(".pdf")) {
                    pdfPath = thirdArg;
                } else if (configPath == null) {
                    configPath = thirdArg;
                }
            }

            CsvParser csvParser = new CsvParser();
            PdfParser pdfParser = new PdfParser();
            EnhancedMergeService mergeService = new EnhancedMergeService();
            EnhancedConfidenceService confidenceService = new EnhancedConfidenceService();

            List<Candidate> csvCandidates = csvParser.parse(csvPath);
            Candidate csvCandidate = csvCandidates.isEmpty() ? new Candidate() : csvCandidates.get(0);
            Candidate resumeCandidate = (pdfPath != null && !pdfPath.trim().isEmpty())
                    ? pdfParser.parse(pdfPath)
                    : new Candidate();

            Candidate mergedCandidate = mergeService.merge(csvCandidate, resumeCandidate);
            confidenceService.calculateAll(mergedCandidate);

            ObjectNode output = (configPath != null && !configPath.trim().isEmpty())
                    ? projectWithConfig(mergedCandidate, configPath)
                    : (ObjectNode) OBJECT_MAPPER.valueToTree(mergedCandidate);

            Path projectRoot = Paths.get("").toAbsolutePath();
            Path outputPath = projectRoot.resolve("candidate.json");
            Files.writeString(outputPath, OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(output));

            System.out.println("Processed candidate successfully.");
            System.out.println("Output saved to: " + outputPath);
            System.out.println(OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(output));
        } catch (Exception e) {
            System.err.println("Error processing candidate: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static ObjectNode projectWithConfig(Candidate candidate, String configPath) throws Exception {
        JsonNode configNode = OBJECT_MAPPER.readTree(new File(configPath));

        if (configNode != null && configNode.has("fields") && configNode.get("fields").isArray()) {
            JsonNode fieldsNode = configNode.get("fields");
            if (fieldsNode.size() > 0 && fieldsNode.get(0).isObject()) {
                ProjectionConfig projectionConfig = OBJECT_MAPPER.treeToValue(configNode, ProjectionConfig.class);
                EnhancedProjectionService projectionService = new EnhancedProjectionService();
                return projectionService.project(candidate, projectionConfig);
            }
        }

        ProjectionService projectionService = new ProjectionService();
        return projectionService.project(candidate, configNode);
    }

    private static void printUsage() {
        System.out.println("Usage: java -cp target/classes com.candidate.Main <csv-file> [pdf-file] [config-file]");
    }
}
