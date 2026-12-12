package com.dearstranger.dto;

import java.time.Instant;

public record ProjectStatsResponse(
        long totalLetters,
        long totalReactions,
        boolean submissionsOpen,
        Instant submissionsCloseAt,
        Instant deliveryDate,
        Instant retentionDeleteAt
) {
}
