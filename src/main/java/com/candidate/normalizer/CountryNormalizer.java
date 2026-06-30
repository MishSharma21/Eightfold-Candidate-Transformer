package com.candidate.normalizer;

import java.util.HashMap;
import java.util.Map;

/**
 * Normalizes country names to ISO-3166 Alpha-2 codes.
 * 
 * Requirement: Countries -> ISO-3166 Alpha-2
 * Examples:
 * - "United States" -> "US"
 * - "India" -> "IN"
 * - "UK" -> "GB"
 */
public class CountryNormalizer {

    private static final Map<String, String> COUNTRY_MAP = new HashMap<>();

    static {
        // North America
        COUNTRY_MAP.put("united states", "US");
        COUNTRY_MAP.put("usa", "US");
        COUNTRY_MAP.put("us", "US");
        COUNTRY_MAP.put("america", "US");
        COUNTRY_MAP.put("canada", "CA");
        COUNTRY_MAP.put("mexico", "MX");

        // Europe
        COUNTRY_MAP.put("united kingdom", "GB");
        COUNTRY_MAP.put("uk", "GB");
        COUNTRY_MAP.put("great britain", "GB");
        COUNTRY_MAP.put("britain", "GB");
        COUNTRY_MAP.put("england", "GB");
        COUNTRY_MAP.put("germany", "DE");
        COUNTRY_MAP.put("france", "FR");
        COUNTRY_MAP.put("italy", "IT");
        COUNTRY_MAP.put("spain", "ES");
        COUNTRY_MAP.put("netherlands", "NL");
        COUNTRY_MAP.put("switzerland", "CH");
        COUNTRY_MAP.put("sweden", "SE");
        COUNTRY_MAP.put("norway", "NO");
        COUNTRY_MAP.put("denmark", "DK");
        COUNTRY_MAP.put("poland", "PL");
        COUNTRY_MAP.put("ireland", "IE");

        // Asia
        COUNTRY_MAP.put("india", "IN");
        COUNTRY_MAP.put("china", "CN");
        COUNTRY_MAP.put("japan", "JP");
        COUNTRY_MAP.put("south korea", "KR");
        COUNTRY_MAP.put("korea", "KR");
        COUNTRY_MAP.put("singapore", "SG");
        COUNTRY_MAP.put("hong kong", "HK");
        COUNTRY_MAP.put("taiwan", "TW");
        COUNTRY_MAP.put("thailand", "TH");
        COUNTRY_MAP.put("malaysia", "MY");
        COUNTRY_MAP.put("indonesia", "ID");
        COUNTRY_MAP.put("philippines", "PH");
        COUNTRY_MAP.put("vietnam", "VN");
        COUNTRY_MAP.put("israel", "IL");
        COUNTRY_MAP.put("united arab emirates", "AE");
        COUNTRY_MAP.put("uae", "AE");
        COUNTRY_MAP.put("dubai", "AE");

        // Oceania
        COUNTRY_MAP.put("australia", "AU");
        COUNTRY_MAP.put("new zealand", "NZ");

        // South America
        COUNTRY_MAP.put("brazil", "BR");
        COUNTRY_MAP.put("argentina", "AR");
        COUNTRY_MAP.put("chile", "CL");
        COUNTRY_MAP.put("colombia", "CO");

        // Africa
        COUNTRY_MAP.put("south africa", "ZA");
        COUNTRY_MAP.put("nigeria", "NG");
        COUNTRY_MAP.put("egypt", "EG");
        COUNTRY_MAP.put("kenya", "KE");

        // If already ISO-3166 Alpha-2, keep as-is
        for (String code : COUNTRY_MAP.values()) {
            COUNTRY_MAP.put(code.toLowerCase(), code);
        }
    }

    /**
     * Normalize country name to ISO-3166 Alpha-2 code.
     * 
     * @param country Country name or code
     * @return ISO-3166 Alpha-2 code or original input if not found
     */
    public String normalize(String country) {
        if (country == null || country.trim().isEmpty()) {
            return country;
        }

        String normalized = COUNTRY_MAP.get(country.toLowerCase().trim());
        return normalized != null ? normalized : country.trim();
    }

    /**
     * Check if the input is already a valid ISO-3166 Alpha-2 code.
     */
    public boolean isValidAlpha2(String code) {
        return code != null && code.length() == 2 && 
               COUNTRY_MAP.containsValue(code.toUpperCase());
    }
}
