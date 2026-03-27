package com.amparee.duplicatecontact.matcher;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

@Component
public class ContactNormalizer {

    public String normalize(String value) {
        if (value == null) {
            return "";
        }

        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        String lowered = trimmed.toLowerCase(Locale.ROOT);
        String withoutAccents = Normalizer.normalize(lowered, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");

        return withoutAccents.replaceAll("\\s+", " ");
    }

    public String normalizeEmail(String email) {
        return normalize(email);
    }

    public String normalizeZipCode(String zipCode) {
        String normalized = normalize(zipCode);
        return normalized.replaceAll("[^a-z0-9]", "");
    }

    public String normalizeAddress(String address) {
        String normalized = normalize(address);
        return normalized.replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }
}
