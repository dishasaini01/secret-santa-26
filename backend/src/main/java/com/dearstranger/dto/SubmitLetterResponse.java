package com.dearstranger.dto;

import java.time.Instant;

public record SubmitLetterResponse(
        String message,
        String receiptToken,
        Instant deliveryDate,
        Instant retentionDeleteAt,
        long totalLettersWaiting
) {
}
