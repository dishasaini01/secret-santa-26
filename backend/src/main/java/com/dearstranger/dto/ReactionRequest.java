package com.dearstranger.dto;

import com.dearstranger.domain.ReactionType;
import jakarta.validation.constraints.NotNull;

public record ReactionRequest(
        @NotNull(message = "Please choose a reaction.")
        ReactionType reaction
) {
}
