package com.candidate;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void mainShouldGenerateCandidateJsonFromCsv() throws Exception {
        Path projectRoot = Paths.get("").toAbsolutePath();
        Path output = projectRoot.resolve("candidate.json");

        Files.deleteIfExists(output);

        Main.main(new String[]{"example-candidates.csv"});

        assertTrue(Files.exists(output), "candidate.json should be created");
        String content = Files.readString(output);
        assertTrue(content.contains("full_name") || content.contains("name") || content.contains("John"),
                "candidate.json should contain candidate data");
    }
}
