package com.amparee.duplicatecontact.dto;

import com.amparee.duplicatecontact.model.MatchAccuracy;

import java.util.List;

public record MatchResultDto(
        String sourceContactId,
        String contactId,
        MatchAccuracy matchAccuracy,
        int numericScore,
        List<String> matchedFields
) {
}
