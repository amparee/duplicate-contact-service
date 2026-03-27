package com.amparee.duplicatecontact.service;

import com.amparee.duplicatecontact.dto.MatchResultDto;
import com.amparee.duplicatecontact.matcher.AddressSimilarityMatcher;
import com.amparee.duplicatecontact.matcher.ContactNormalizer;
import com.amparee.duplicatecontact.model.Contact;
import com.amparee.duplicatecontact.scorer.ContactScorer;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvContactsMatchingTest {

    @Test
    void shouldReadContactsFromCsvAndReturnMatches() throws IOException {
        ContactNormalizer normalizer = new ContactNormalizer();
        DuplicateContactService service = new DuplicateContactService(
                new ContactScorer(normalizer, new AddressSimilarityMatcher(normalizer))
        );

        List<Contact> contacts = readContactsFromCsv("contacts.csv");
        List<MatchResultDto> matches = service.findMatches(contacts);

        System.out.println("Loaded contacts: " + contacts.size());
        System.out.println("Detected matches: " + matches.size());
        System.out.println("Sample matches (up to 40):");
        matches.stream()
                .limit(40)
                .forEach(match -> System.out.println(
                        " - " + match.sourceContactId() + " -> " + match.contactId()
                                + " | score=" + match.numericScore()
                                + " | accuracy=" + match.matchAccuracy()
                                + " | fields=" + match.matchedFields()
                ));

        assertEquals(1000, contacts.size());
        assertFalse(matches.isEmpty());

        assertTrue(matches.stream().allMatch(match -> match.numericScore() >= 25));

        Set<String> directedPairs = new HashSet<>();
        for (MatchResultDto match : matches) {
            String forward = match.sourceContactId() + "->" + match.contactId();
            String reverse = match.contactId() + "->" + match.sourceContactId();
            assertFalse(directedPairs.contains(reverse));
            directedPairs.add(forward);
        }
    }

    private List<Contact> readContactsFromCsv(String resourceName) throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourceName);
        if (inputStream == null) {
            throw new IOException("Resource not found: " + resourceName);
        }

        List<Contact> contacts = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] columns = splitCsvLine(line);
                contacts.add(new Contact(
                        cleanCsvValue(columns[0]),
                        cleanCsvValue(columns[1]),
                        cleanCsvValue(columns[2]),
                        cleanCsvValue(columns[3]),
                        cleanCsvValue(columns[4]),
                        cleanCsvValue(columns[5])
                ));
            }
        }

        return contacts;
    }

    private String[] splitCsvLine(String line) {
        String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        if (columns.length != 6) {
            throw new IllegalArgumentException("Unexpected CSV format: " + line);
        }
        return columns;
    }

    private String cleanCsvValue(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        if (trimmed.isBlank()) {
            return null;
        }
        return trimmed.replace("\"\"", "\"");
    }
}
