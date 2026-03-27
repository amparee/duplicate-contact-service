package com.amparee.duplicatecontact.service;

import com.amparee.duplicatecontact.dto.MatchResultDto;
import com.amparee.duplicatecontact.matcher.AddressSimilarityMatcher;
import com.amparee.duplicatecontact.matcher.ContactNormalizer;
import com.amparee.duplicatecontact.model.Contact;
import com.amparee.duplicatecontact.model.MatchAccuracy;
import com.amparee.duplicatecontact.scorer.ContactScorer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuplicateContactServiceTest {

    private DuplicateContactService service;

    @BeforeEach
    void setUp() {
        ContactNormalizer normalizer = new ContactNormalizer();
        ContactScorer scorer = new ContactScorer(
                normalizer,
                new AddressSimilarityMatcher(normalizer)
        );
        service = new DuplicateContactService(scorer);
    }

    @Test
    void shouldReturnMultipleMatchesForSingleContactWithoutMirrorDuplicates() {
        Contact a = new Contact("A", "Alice", "Smith", "alice@example.com", "10001", "100 Main St");
        Contact b = new Contact("B", "Other", "Person", "alice@example.com", "99999", "7 Elm Way");
        Contact c = new Contact("C", "Alice", "Smith", "alice.two@example.com", "10001", "100 Main Street Apt 2");

        List<MatchResultDto> results = service.findMatches(List.of(a, b, c));

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(it -> it.sourceContactId().equals("A") && it.contactId().equals("B")));
        assertTrue(results.stream().anyMatch(it -> it.sourceContactId().equals("A") && it.contactId().equals("C")));
        assertFalse(results.stream().anyMatch(it -> it.sourceContactId().equals("B") && it.contactId().equals("A")));
        assertFalse(results.stream().anyMatch(it -> it.sourceContactId().equals("C") && it.contactId().equals("A")));
    }

    @Test
    void shouldMapThresholdsToHighMediumAndLow() {
        Contact highLeft = new Contact("1", "John", "Doe", "john@example.com", "10001", "12 Main St");
        Contact highRight = new Contact("2", "John", "Doe", "john@example.com", "10001", "12 Main Street");

        Contact mediumLeft = new Contact("3", "Jane", "Stone", "jane@example.com", "30303", "44 Market Street");
        Contact mediumRight = new Contact("4", "Jane", "Other", "other@example.com", "30303", "44 Market");

        Contact lowLeft = new Contact("5", "Anna", "Lopez", "anna1@example.com", "60606", "9 Cedar Road");
        Contact lowRight = new Contact("6", "Anne", "Lopez", "anna2@example.com", "99999", "100 Elsewhere Ave");

        MatchResultDto high = service.findMatches(List.of(highLeft, highRight)).get(0);
        MatchResultDto medium = service.findMatches(List.of(mediumLeft, mediumRight)).get(0);
        MatchResultDto low = service.findMatches(List.of(lowLeft, lowRight)).get(0);

        assertEquals(110, high.numericScore());
        assertEquals(MatchAccuracy.HIGH, high.matchAccuracy());

        assertEquals(40, medium.numericScore());
        assertEquals(MatchAccuracy.MEDIUM, medium.matchAccuracy());

        assertEquals(25, low.numericScore());
        assertEquals(MatchAccuracy.LOW, low.matchAccuracy());
    }

    @Test
    void shouldIgnoreNullContactsAndBlankIds() {
        Contact validA = new Contact("A", "John", "Doe", "john@example.com", "10001", "12 Main St");
        Contact blankId = new Contact(" ", "John", "Doe", "john@example.com", "10001", "12 Main St");
        Contact validB = new Contact("B", "John", "Doe", "john@example.com", "10001", "12 Main St");

        List<MatchResultDto> results = service.findMatches(Arrays.asList(validA, null, blankId, validB));

        assertEquals(1, results.size());
        assertEquals("A", results.get(0).sourceContactId());
        assertEquals("B", results.get(0).contactId());
    }

    @Test
    void shouldIgnoreMatchesBelowLowThreshold() {
        Contact left = new Contact("1", "Alex", "Stone", "a1@example.com", "11111", "1 First Ave");
        Contact right = new Contact("2", "Alexis", "Brown", "a2@example.com", "99999", "77 Other St");

        List<MatchResultDto> results = service.findMatches(List.of(left, right));

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldNotReturnEntriesForUnmatchedContacts() {
        Contact matchedA = new Contact("A", "Alice", "Stone", "alice@example.com", "10001", "12 Main St");
        Contact matchedB = new Contact("B", "Xavier", "Cole", "alice@example.com", "90001", "88 Other Ave");
        Contact unmatched = new Contact("C", "Bruno", "Kane", "bruno@example.com", "77777", "1 Remote Road");

        List<MatchResultDto> results = service.findMatches(List.of(matchedA, matchedB, unmatched));

        assertEquals(1, results.size());
        assertEquals("A", results.get(0).sourceContactId());
        assertEquals("B", results.get(0).contactId());
        assertFalse(results.stream().anyMatch(match ->
                match.sourceContactId().equals("C") || match.contactId().equals("C")));
    }
}
