package com.amparee.duplicatecontact.service;

import com.amparee.duplicatecontact.dto.MatchResultDto;
import com.amparee.duplicatecontact.model.Contact;
import com.amparee.duplicatecontact.model.MatchAccuracy;
import com.amparee.duplicatecontact.scorer.ContactScorer;
import com.amparee.duplicatecontact.scorer.ScoreResult;
import com.amparee.duplicatecontact.scorer.ScoringPolicy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class DuplicateContactService {

    private final ContactScorer contactScorer;

    public DuplicateContactService(ContactScorer contactScorer) {
        this.contactScorer = contactScorer;
    }

    public List<MatchResultDto> findMatches(List<Contact> contacts) {
        if (contacts == null || contacts.isEmpty()) {
            return Collections.emptyList();
        }

        List<Contact> validContacts = contacts.stream()
                .filter(contact -> contact != null && hasText(contact.id()))
                .toList();

        List<MatchResultDto> matches = new ArrayList<>();
        for (int i = 0; i < validContacts.size(); i++) {
            Contact left = validContacts.get(i);
            for (int j = i + 1; j < validContacts.size(); j++) {
                Contact right = validContacts.get(j);

                ScoreResult scoreResult = contactScorer.score(left, right);
                MatchAccuracy accuracy = ScoringPolicy.toAccuracy(scoreResult.score());
                if (accuracy == null) {
                    continue;
                }

                matches.add(new MatchResultDto(
                        left.id(),
                        right.id(),
                        accuracy,
                        scoreResult.score(),
                        scoreResult.matchedFields()
                ));
            }
        }

        return List.copyOf(matches);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
