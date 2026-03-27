package com.amparee.duplicatecontact.matcher;

import org.springframework.stereotype.Component;

@Component
public class AddressSimilarityMatcher {

    private final ContactNormalizer normalizer;

    public AddressSimilarityMatcher(ContactNormalizer normalizer) {
        this.normalizer = normalizer;
    }

    public boolean isSimilar(String leftAddress, String rightAddress) {
        String left = normalizer.normalizeAddress(leftAddress);
        String right = normalizer.normalizeAddress(rightAddress);

        if (left.isBlank() || right.isBlank()) {
            return false;
        }

        return left.equals(right) || left.contains(right) || right.contains(left);
    }
}
