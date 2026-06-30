package com.candidate.service;

import com.candidate.model.Candidate;
import com.candidate.model.Skill;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * DEPRECATED: Use EnhancedProjectionService instead.
 * Kept for backwards compatibility only.
 */
@Deprecated
public class ProjectionService {

    private final ObjectMapper objectMapper;

    public ProjectionService() {
        this.objectMapper = new ObjectMapper();
    }

    public ObjectNode project(Candidate candidate, JsonNode config) {
        ObjectNode result = objectMapper.createObjectNode();

        // If no config, return full candidate
        if (config == null) {
            return objectMapper.valueToTree(candidate);
        }

        // Get fields to include
        JsonNode fieldsNode = config.get("fields");
        if (fieldsNode != null && fieldsNode.isArray()) {
            for (JsonNode fieldNode : fieldsNode) {
                String field = fieldNode.asText();
                addField(result, candidate, field);
            }
        }

        // Apply custom mappings
        JsonNode mappingsNode = config.get("mappings");
        if (mappingsNode != null && mappingsNode.isObject()) {
            mappingsNode.fields().forEachRemaining(entry -> {
                String targetField = entry.getKey();
                String sourceField = entry.getValue().asText();
                addMapping(result, candidate, targetField, sourceField);
            });
        }

        return result;
    }

    private void addField(ObjectNode result, Candidate candidate, String field) {
        switch (field) {
            case "name":
            case "full_name":
                if (candidate.getFullName() != null) {
                    result.put("full_name", candidate.getFullName());
                }
                break;
            case "emails":
                if (candidate.getEmails() != null && !candidate.getEmails().isEmpty()) {
                    ArrayNode emails = result.putArray("emails");
                    candidate.getEmails().forEach(emails::add);
                }
                break;
            case "phones":
                if (candidate.getPhones() != null && !candidate.getPhones().isEmpty()) {
                    ArrayNode phones = result.putArray("phones");
                    candidate.getPhones().forEach(phones::add);
                }
                break;
            case "skills":
                if (candidate.getSkills() != null && !candidate.getSkills().isEmpty()) {
                    ArrayNode skills = result.putArray("skills");
                    for (Skill skill : candidate.getSkills()) {
                        skills.add(skill.getName());
                    }
                }
                break;
            case "headline":
                if (candidate.getHeadline() != null) {
                    result.put("headline", candidate.getHeadline());
                }
                break;
            case "confidence":
            case "overall_confidence":
                result.put("overall_confidence", candidate.getOverallConfidence());
                break;
        }
    }

    private void addMapping(ObjectNode result, Candidate candidate, String targetField, String sourceField) {
        // Handle array indexing like "emails[0]"
        if (sourceField.contains("[")) {
            String field = sourceField.substring(0, sourceField.indexOf("["));
            int index = Integer.parseInt(sourceField.substring(
                    sourceField.indexOf("[") + 1,
                    sourceField.indexOf("]")
            ));

            if ("emails".equals(field) && candidate.getEmails().size() > index) {
                result.put(targetField, candidate.getEmails().get(index));
            } else if ("phones".equals(field) && candidate.getPhones().size() > index) {
                result.put(targetField, candidate.getPhones().get(index));
            }
        }
    }
}
