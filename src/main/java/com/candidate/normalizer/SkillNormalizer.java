package com.candidate.normalizer;

import java.util.HashMap;
import java.util.Map;

/**
 * Normalizes skill names to canonical forms.
 * 
 * Requirement: Skills - canonical names
 * Examples:
 * - "Java SE" -> "Java"
 * - "java programming" -> "Java"
 * - "JS" -> "JavaScript"
 * 
 * Design Decision:
 * - Use HashMap for O(1) lookup performance
 * - Covers common variations for popular technologies
 * - Case-insensitive matching
 * - Returns capitalized form for unknown skills
 */
public class SkillNormalizer {

    private static final Map<String, String> SKILL_MAP = new HashMap<>();

    static {
        // Java variations - Requirement example: Java SE -> Java, java programming -> Java
        SKILL_MAP.put("java", "Java");
        SKILL_MAP.put("java se", "Java");
        SKILL_MAP.put("java programming", "Java");
        SKILL_MAP.put("core java", "Java");
        SKILL_MAP.put("java8", "Java");
        SKILL_MAP.put("java 8", "Java");
        SKILL_MAP.put("java11", "Java");
        SKILL_MAP.put("java 11", "Java");
        SKILL_MAP.put("java17", "Java");
        SKILL_MAP.put("java 17", "Java");

        // JavaScript variations - Requirement example: JS -> JavaScript
        SKILL_MAP.put("js", "JavaScript");
        SKILL_MAP.put("javascript", "JavaScript");
        SKILL_MAP.put("java script", "JavaScript");
        SKILL_MAP.put("ecmascript", "JavaScript");
        SKILL_MAP.put("es6", "JavaScript");
        SKILL_MAP.put("es2015", "JavaScript");

        // TypeScript variations
        SKILL_MAP.put("ts", "TypeScript");
        SKILL_MAP.put("typescript", "TypeScript");
        SKILL_MAP.put("type script", "TypeScript");

        // React variations
        SKILL_MAP.put("react", "React");
        SKILL_MAP.put("react js", "React");
        SKILL_MAP.put("react.js", "React");
        SKILL_MAP.put("reactjs", "React");

        // Node.js variations
        SKILL_MAP.put("node", "Node.js");
        SKILL_MAP.put("nodejs", "Node.js");
        SKILL_MAP.put("node js", "Node.js");
        SKILL_MAP.put("node.js", "Node.js");

        // Python variations
        SKILL_MAP.put("python", "Python");
        SKILL_MAP.put("python3", "Python");
        SKILL_MAP.put("python 3", "Python");
        SKILL_MAP.put("python2", "Python");
        SKILL_MAP.put("python programming", "Python");

        // C++ variations
        SKILL_MAP.put("c++", "C++");
        SKILL_MAP.put("cpp", "C++");
        SKILL_MAP.put("cplusplus", "C++");

        // C# variations
        SKILL_MAP.put("c#", "C#");
        SKILL_MAP.put("csharp", "C#");
        SKILL_MAP.put("c sharp", "C#");

        // Spring Framework variations
        SKILL_MAP.put("spring", "Spring");
        SKILL_MAP.put("spring framework", "Spring");
        SKILL_MAP.put("spring boot", "Spring Boot");
        SKILL_MAP.put("springboot", "Spring Boot");

        // Docker variations
        SKILL_MAP.put("docker", "Docker");
        SKILL_MAP.put("docker container", "Docker");

        // Kubernetes variations
        SKILL_MAP.put("kubernetes", "Kubernetes");
        SKILL_MAP.put("k8s", "Kubernetes");

        // AWS variations
        SKILL_MAP.put("aws", "AWS");
        SKILL_MAP.put("amazon web services", "AWS");

        // Azure variations
        SKILL_MAP.put("azure", "Azure");
        SKILL_MAP.put("microsoft azure", "Azure");

        // GCP variations
        SKILL_MAP.put("gcp", "GCP");
        SKILL_MAP.put("google cloud", "GCP");
        SKILL_MAP.put("google cloud platform", "GCP");

        // SQL variations
        SKILL_MAP.put("sql", "SQL");
        SKILL_MAP.put("mysql", "MySQL");
        SKILL_MAP.put("postgresql", "PostgreSQL");
        SKILL_MAP.put("postgres", "PostgreSQL");
        SKILL_MAP.put("oracle", "Oracle");
        SKILL_MAP.put("mssql", "SQL Server");
        SKILL_MAP.put("sql server", "SQL Server");

        // NoSQL databases
        SKILL_MAP.put("mongodb", "MongoDB");
        SKILL_MAP.put("mongo", "MongoDB");
        SKILL_MAP.put("redis", "Redis");
        SKILL_MAP.put("cassandra", "Cassandra");

        // Frontend frameworks
        SKILL_MAP.put("angular", "Angular");
        SKILL_MAP.put("angularjs", "AngularJS");
        SKILL_MAP.put("vue", "Vue.js");
        SKILL_MAP.put("vuejs", "Vue.js");
        SKILL_MAP.put("vue.js", "Vue.js");

        // Other popular skills
        SKILL_MAP.put("git", "Git");
        SKILL_MAP.put("jenkins", "Jenkins");
        SKILL_MAP.put("maven", "Maven");
        SKILL_MAP.put("gradle", "Gradle");
        SKILL_MAP.put("rest", "REST");
        SKILL_MAP.put("rest api", "REST");
        SKILL_MAP.put("restful", "REST");
        SKILL_MAP.put("graphql", "GraphQL");
        SKILL_MAP.put("machine learning", "Machine Learning");
        SKILL_MAP.put("ml", "Machine Learning");
        SKILL_MAP.put("artificial intelligence", "AI");
        SKILL_MAP.put("ai", "AI");
        SKILL_MAP.put("data science", "Data Science");
    }

    /**
     * Normalize skill name to canonical form.
     * 
     * Strategy:
     * 1. Lowercase and trim input
     * 2. Look up in skill map
     * 3. Return canonical form if found
     * 4. Return capitalized original if not found
     * 
     * @param skill Input skill name
     * @return Canonical skill name
     */
    public String normalize(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            return skill;
        }

        String key = skill.toLowerCase().trim();
        String normalized = SKILL_MAP.get(key);
        
        if (normalized != null) {
            return normalized;
        }
        
        // Not found - return capitalized version
        return capitalizeFirst(skill.trim());
    }

    /**
     * Capitalize first letter of each word.
     */
    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
            }
            if (i < words.length - 1) {
                result.append(" ");
            }
        }
        
        return result.toString();
    }
}
