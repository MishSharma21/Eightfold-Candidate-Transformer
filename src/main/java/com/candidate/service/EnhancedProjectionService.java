package com.candidate.service;

import com.candidate.config.ProjectionConfig;
import com.candidate.model.Candidate;
import com.candidate.model.Education;
import com.candidate.model.Experience;
import com.candidate.model.Skill;
import com.candidate.normalizer.DateNormalizer;
import com.candidate.normalizer.PhoneNormalizer;
import com.candidate.normalizer.SkillNormalizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Enhanced Projection Service with FULL config schema support.
 * 
 * Requirement: Implement runtime config EXACTLY like assignment.
 * 
 * Supports:
 * - path: output field name
 * - from: source field or expression (e.g., "emails[0]", "full_name")
 * - type: data type (string, array, object)
 * - normalize: normalization to apply (E164, lowercase, canonical)
 * - required: whether field is required
 * - include_confidence: include field_confidence in output
 * - include_provenance: include provenance array in output
 * - on_missing: "null" (return null) or "error" (throw validation error)
 * 
 * Example config:
 * {
 *   "fields": [
 *     {
 *       "path": "primary_email",
 *       "from": "emails[0]",
 *       "type": "string",
 *       "required": true
 *     },
 *     {
 *       "path": "phone",
 *       "from": "phones[0]",
 *       "normalize": "E164"
 *     }
 *   ],
 *   "include_confidence": true,
 *   "include_provenance": true,
 *   "on_missing": "null"
 * }
 */
public class EnhancedProjectionService {

    private final ObjectMapper objectMapper;
    private final PhoneNormalizer phoneNormalizer;
    private final SkillNormalizer skillNormalizer;
    private final DateNormalizer dateNormalizer;

    public EnhancedProjectionService() {
        this.objectMapper = new ObjectMapper();
        this.phoneNormalizer = new PhoneNormalizer();
        this.skillNormalizer = new SkillNormalizer();
        this.dateNormalizer = new DateNormalizer();
    }

    /**
     * Project candidate data according to configuration.
     * 
     * @param candidate Source candidate
     * @param config Projection configuration
     * @return Projected JSON object
     * @throws ValidationException if required field missing and on_missing="error"
     */
    public ObjectNode project(Candidate candidate, ProjectionConfig config) throws ValidationException {
        ObjectNode result = objectMapper.createObjectNode();
        List<String> missingRequired = new ArrayList<>();

        // Project each configured field
        for (ProjectionConfig.FieldConfig fieldConfig : config.getFields()) {
            Object value = extractValue(candidate, fieldConfig.getFrom());
            
            // Apply normalization if specified
            if (value != null && fieldConfig.getNormalize() != null) {
                value = applyNormalization(value, fieldConfig.getNormalize());
            }

            // Handle required fields
            if (fieldConfig.isRequired() && (value == null || isEmpty(value))) {
                missingRequired.add(fieldConfig.getPath());
                
                if ("error".equalsIgnoreCase(config.getOnMissing())) {
                    throw new ValidationException("Required field missing: " + fieldConfig.getPath());
                }
                // If on_missing="null", will add null below
            }

            // Add value to result
            addValueToResult(result, fieldConfig.getPath(), value);
        }

        // Include confidence if requested
        if (config.isIncludeConfidence()) {
            result.put("overall_confidence", candidate.getOverallConfidence());
            result.set("field_confidence", objectMapper.valueToTree(candidate.getFieldConfidence()));
        }

        // Include provenance if requested
        if (config.isIncludeProvenance()) {
            result.set("provenance", objectMapper.valueToTree(candidate.getProvenance()));
        }

        // If on_missing="error" and we have missing required fields, throw
        if ("error".equalsIgnoreCase(config.getOnMissing()) && !missingRequired.isEmpty()) {
            throw new ValidationException("Required fields missing: " + String.join(", ", missingRequired));
        }

        return result;
    }

    /**
     * Extract value from candidate using path expression.
     * 
     * Supports:
     * - Simple fields: "full_name", "location"
     * - Array access: "emails[0]", "skills[1]"
     * - Nested: "experience[0].company"
     */
    private Object extractValue(Candidate candidate, String from) {
        if (from == null) {
            return null;
        }

        // Handle array indexing
        if (from.contains("[")) {
            return extractArrayValue(candidate, from);
        }

        // Simple field access
        switch (from) {
            case "candidate_id":
                return candidate.getCandidateId();
            case "full_name":
                return candidate.getFullName();
            case "emails":
                return candidate.getEmails();
            case "phones":
                return candidate.getPhones();
            case "location":
                return candidate.getLocation();
            case "headline":
                return candidate.getHeadline();
            case "years_experience":
                return candidate.getYearsExperience();
            case "skills":
                return candidate.getSkills();
            case "experience":
                return candidate.getExperience();
            case "education":
                return candidate.getEducation();
            case "links":
                return candidate.getLinks();
            default:
                return null;
        }
    }

    /**
     * Extract array value like "emails[0]" or "experience[0].company".
     */
    private Object extractArrayValue(Candidate candidate, String from) {
        String field = from.substring(0, from.indexOf("["));
        int startIdx = from.indexOf("[") + 1;
        int endIdx = from.indexOf("]");
        int index = Integer.parseInt(from.substring(startIdx, endIdx));

        // Check for nested access like "experience[0].company"
        String nestedField = null;
        if (from.length() > endIdx + 1 && from.charAt(endIdx + 1) == '.') {
            nestedField = from.substring(endIdx + 2);
        }

        List<?> list = null;
        switch (field) {
            case "emails":
                list = candidate.getEmails();
                break;
            case "phones":
                list = candidate.getPhones();
                break;
            case "skills":
                list = candidate.getSkills();
                break;
            case "experience":
                list = candidate.getExperience();
                break;
            case "education":
                list = candidate.getEducation();
                break;
            case "links":
                list = candidate.getLinks();
                break;
        }

        if (list == null || index >= list.size()) {
            return null;
        }

        Object item = list.get(index);

        // Handle nested field access
        if (nestedField != null && item != null) {
            return extractNestedField(item, nestedField);
        }

        // Handle Skill objects - extract name
        if (item instanceof Skill) {
            return ((Skill) item).getName();
        }

        return item;
    }

    /**
     * Extract nested field from object (e.g., company from Experience).
     */
    private Object extractNestedField(Object obj, String field) {
        if (obj instanceof Experience) {
            Experience exp = (Experience) obj;
            switch (field) {
                case "company": return exp.getCompany();
                case "role": return exp.getRole();
                case "startDate": return exp.getStartDate();
                case "endDate": return exp.getEndDate();
                case "description": return exp.getDescription();
            }
        } else if (obj instanceof Education) {
            Education edu = (Education) obj;
            switch (field) {
                case "institution": return edu.getInstitution();
                case "degree": return edu.getDegree();
                case "field": return edu.getField();
                case "startDate": return edu.getStartDate();
                case "endDate": return edu.getEndDate();
            }
        }
        return null;
    }

    /**
     * Apply normalization to value.
     */
    private Object applyNormalization(Object value, String normalize) {
        if (value == null) {
            return null;
        }

        switch (normalize.toUpperCase()) {
            case "E164":
                if (value instanceof String) {
                    return phoneNormalizer.normalize((String) value);
                } else if (value instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> phones = (List<String>) value;
                    List<String> normalized = new ArrayList<>();
                    for (String phone : phones) {
                        normalized.add(phoneNormalizer.normalize(phone));
                    }
                    return normalized;
                }
                break;

            case "LOWERCASE":
                if (value instanceof String) {
                    return ((String) value).toLowerCase();
                }
                break;

            case "UPPERCASE":
                if (value instanceof String) {
                    return ((String) value).toUpperCase();
                }
                break;

            case "CANONICAL":
                if (value instanceof String) {
                    return skillNormalizer.normalize((String) value);
                } else if (value instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> skills = (List<String>) value;
                    List<String> normalized = new ArrayList<>();
                    for (String skill : skills) {
                        normalized.add(skillNormalizer.normalize(skill));
                    }
                    return normalized;
                }
                break;

            case "YYYY-MM":
                if (value instanceof String) {
                    return dateNormalizer.normalize((String) value);
                }
                break;
        }

        return value;
    }

    /**
     * Add value to result JSON, handling different types.
     */
    private void addValueToResult(ObjectNode result, String path, Object value) {
        if (value == null) {
            result.putNull(path);
        } else if (value instanceof String) {
            result.put(path, (String) value);
        } else if (value instanceof Integer) {
            result.put(path, (Integer) value);
        } else if (value instanceof Double) {
            result.put(path, (Double) value);
        } else if (value instanceof Boolean) {
            result.put(path, (Boolean) value);
        } else if (value instanceof List) {
            ArrayNode arrayNode = result.putArray(path);
            for (Object item : (List<?>) value) {
                if (item instanceof String) {
                    arrayNode.add((String) item);
                } else {
                    arrayNode.addPOJO(item);
                }
            }
        } else {
            // Complex object - use Jackson
            result.set(path, objectMapper.valueToTree(value));
        }
    }

    /**
     * Check if value is empty (null, empty string, empty collection).
     */
    private boolean isEmpty(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String) {
            return ((String) value).trim().isEmpty();
        }
        if (value instanceof List) {
            return ((List<?>) value).isEmpty();
        }
        return false;
    }

    /**
     * Validation exception for required field errors.
     */
    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}
