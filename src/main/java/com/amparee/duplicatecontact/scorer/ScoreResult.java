package com.amparee.duplicatecontact.scorer;

import java.util.List;

public record ScoreResult(int score, List<String> matchedFields) {
}
