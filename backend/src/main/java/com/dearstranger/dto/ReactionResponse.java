package com.dearstranger.dto;

import com.dearstranger.domain.ReactionType;

import java.time.Instant;

public record ReactionResponse(
        ReactionType reaction,
        Instant reactedAt,
        String thankYouMessage
) {
}
