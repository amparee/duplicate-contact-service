package com.amparee.duplicatecontact.scorer;

import com.amparee.duplicatecontact.matcher.AddressSimilarityMatcher;
import com.amparee.duplicatecontact.matcher.ContactNormalizer;
import com.amparee.duplicatecontact.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactScorerTest {

    private ContactScorer contactScorer;

    @BeforeEach
    void setUp() {
        ContactNormalizer normalizer = new ContactNormalizer();
        contactScorer = new ContactScorer(normalizer, new AddressSimilarityMatcher(normalizer));
    }

    @Test
    void shouldScoreExactEmailMatch() {
        Contact left = new Contact("1", "Laura", "Smith", "alice@example.com", "10001", "12 Main St");
        Contact right = new Contact("2", "Peter", "Smyth", "alice@example.com", "90210", "9 Sunset Blvd");

        ScoreResult result = contactScorer.score(left, right);

        assertEquals(ScoringPolicy.EXACT_EMAIL, result.score());
        assertEquals(1, result.matchedFields().size());
        assertTrue(result.matchedFields().contains("email"));
    }

    @Test
    void shouldScoreExactFirstAndLastNameIndependently() {
        Contact left = new Contact("1", "John", "Doe", "john1@example.com", "10001", "12 Main St");
        Contact right = new Contact("2", "john", "doe", "john2@example.com", "90210", "9 Sunset Blvd");

        ScoreResult result = contactScorer.score(left, right);

        assertEquals(ScoringPolicy.EXACT_FIRST_NAME + ScoringPolicy.EXACT_LAST_NAME, result.score());
        assertTrue(result.matchedFields().contains("firstName"));
        assertTrue(result.matchedFields().contains("lastName"));
    }

    @Test
    void shouldScoreZipAndAddressMatch() {
        Contact left = new Contact("1", "Ana", "Perez", "ana1@example.com", "10001", "123 Main Street Apt 2");
        Contact right = new Contact("2", "Maria", "Lopez", "ana2@example.com", "10001", "123 Main Street");

        ScoreResult result = contactScorer.score(left, right);

        assertEquals(ScoringPolicy.EXACT_ZIP_CODE + ScoringPolicy.SIMILAR_ADDRESS, result.score());
        assertTrue(result.matchedFields().contains("zipCode"));
        assertTrue(result.matchedFields().contains("address"));
    }

    @Test
    void shouldScoreWeakFirstNameMatchByPrefix() {
        Contact left = new Contact("1", "Alicia", "Stone", "a1@example.com", "10001", "12 Main St");
        Contact right = new Contact("2", "Alice", "Jones", "a2@example.com", "99999", "90 Sunset Blvd");

        ScoreResult result = contactScorer.score(left, right);

        assertEquals(ScoringPolicy.SIMILAR_FIRST_NAME, result.score());
        assertEquals(1, result.matchedFields().size());
        assertTrue(result.matchedFields().contains("firstName"));
    }

    @Test
    void shouldHandleNullAndBlankFields() {
        Contact left = new Contact("1", null, " ", null, null, null);
        Contact right = new Contact("2", "", null, " ", " ", " ");

        ScoreResult result = contactScorer.score(left, right);

        assertEquals(0, result.score());
        assertTrue(result.matchedFields().isEmpty());
    }
}
