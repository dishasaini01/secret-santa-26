package com.dearstranger.dto;

import com.dearstranger.domain.ReactionType;

import java.time.Instant;

public record ReceivedLetterResponse(
        String content,
        String noteToSelf,
        Instant deliveredAt,
        ReactionType reaction,
        Instant reactedAt
) {
}
