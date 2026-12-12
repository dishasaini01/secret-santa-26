package com.dearstranger.dto;

import com.dearstranger.domain.ReactionType;

import java.time.Instant;

public record ReceiptStatusResponse(
        boolean delivered,
        boolean hasReaction,
        ReactionType reaction,
        String statusMessage,
        Instant createdAt
) {
}
