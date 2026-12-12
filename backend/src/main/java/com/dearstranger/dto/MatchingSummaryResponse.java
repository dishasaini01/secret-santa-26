package com.dearstranger.dto;

public record MatchingSummaryResponse(
        int eligibleParticipants,
        int assignmentsCreated,
        boolean fallbackUsed,
        String message
) {
}
