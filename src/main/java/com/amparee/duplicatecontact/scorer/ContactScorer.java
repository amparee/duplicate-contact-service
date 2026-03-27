package com.amparee.duplicatecontact.scorer;

import com.amparee.duplicatecontact.matcher.AddressSimilarityMatcher;
import com.amparee.duplicatecontact.matcher.ContactNormalizer;
import com.amparee.duplicatecontact.model.Contact;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ContactScorer {

    private final ContactNormalizer normalizer;
    private final AddressSimilarityMatcher addressMatcher;

    public ContactScorer(ContactNormalizer normalizer, AddressSimilarityMatcher addressMatcher) {
        this.normalizer = normalizer;
        this.addressMatcher = addressMatcher;
    }

    public ScoreResult score(Contact left, Contact right) {
        int score = 0;
        List<String> matchedFields = new ArrayList<>();

        String leftEmail = normalizer.normalizeEmail(left.email());
        String rightEmail = normalizer.normalizeEmail(right.email());
        if (!leftEmail.isBlank() && leftEmail.equals(rightEmail)) {
            score += ScoringPolicy.EXACT_EMAIL;
            matchedFields.add("email");
        }

        String leftFirstName = normalizer.normalize(left.firstName());
        String rightFirstName = normalizer.normalize(right.firstName());
        if (!leftFirstName.isBlank() && leftFirstName.equals(rightFirstName)) {
            score += ScoringPolicy.EXACT_FIRST_NAME;
            matchedFields.add("firstName");
        } else if (hasSameFirstNamePrefix(leftFirstName, rightFirstName)) {
            score += ScoringPolicy.SIMILAR_FIRST_NAME;
            matchedFields.add("firstName");
        }

        String leftLastName = normalizer.normalize(left.lastName());
        String rightLastName = normalizer.normalize(right.lastName());
        if (!leftLastName.isBlank() && leftLastName.equals(rightLastName)) {
            score += ScoringPolicy.EXACT_LAST_NAME;
            matchedFields.add("lastName");
        }

        String leftZipCode = normalizer.normalizeZipCode(left.zipCode());
        String rightZipCode = normalizer.normalizeZipCode(right.zipCode());
        if (!leftZipCode.isBlank() && leftZipCode.equals(rightZipCode)) {
            score += ScoringPolicy.EXACT_ZIP_CODE;
            matchedFields.add("zipCode");
        }

        if (addressMatcher.isSimilar(left.address(), right.address())) {
            score += ScoringPolicy.SIMILAR_ADDRESS;
            matchedFields.add("address");
        }

        return new ScoreResult(score, List.copyOf(matchedFields));
    }

    private boolean hasSameFirstNamePrefix(String leftFirstName, String rightFirstName) {
        if (leftFirstName.isBlank() || rightFirstName.isBlank()) {
            return false;
        }

        if (leftFirstName.length() < 3 || rightFirstName.length() < 3) {
            return false;
        }

        return leftFirstName.substring(0, 3).equals(rightFirstName.substring(0, 3));
    }
}
