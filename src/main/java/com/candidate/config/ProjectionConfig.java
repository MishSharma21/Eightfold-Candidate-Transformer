package com.candidate.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

/**
 * Configuration model for output projection.
 * 
 * Supports full assignment schema:
 * - fields[] with path, from, type, normalize, required
 * - include_confidence
 * - include_provenance
 * - on_missing ("null" or "error")
 */
public class ProjectionConfig {
    
    private List<FieldConfig> fields = new ArrayList<>();
    
    @JsonProperty("include_confidence")
    private boolean includeConfidence = false;
    
    @JsonProperty("include_provenance")
    private boolean includeProvenance = false;
    
    @JsonProperty("on_missing")
    private String onMissing = "null"; // "null" or "error"

    public List<FieldConfig> getFields() {
        return fields;
    }

    public void setFields(List<FieldConfig> fields) {
        this.fields = fields;
    }

    public boolean isIncludeConfidence() {
        return includeConfidence;
    }

    public void setIncludeConfidence(boolean includeConfidence) {
        this.includeConfidence = includeConfidence;
    }

    public boolean isIncludeProvenance() {
        return includeProvenance;
    }

    public void setIncludeProvenance(boolean includeProvenance) {
        this.includeProvenance = includeProvenance;
    }

    public String getOnMissing() {
        return onMissing;
    }

    public void setOnMissing(String onMissing) {
        this.onMissing = onMissing;
    }

    /**
     * Field configuration for projection.
     */
    public static class FieldConfig {
        private String path;        // Output field name
        private String from;        // Source field or expression (e.g., "emails[0]")
        private String type;        // Data type (optional)
        private String normalize;   // Normalization to apply (optional)
        private boolean required;   // Is field required?

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getNormalize() {
            return normalize;
        }

        public void setNormalize(String normalize) {
            this.normalize = normalize;
        }

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }
    }
}
