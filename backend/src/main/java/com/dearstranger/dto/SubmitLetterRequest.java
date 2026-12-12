package com.dearstranger.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitLetterRequest(
        @NotBlank(message = "Please enter a letter for a stranger.")
        @Size(max = 1500, message = "Your letter is a bit too long.")
        String content,

        @NotBlank(message = "Please enter your email address so we can send you a letter on December 25.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 320, message = "Email address is too long.")
        String email,

        @Size(max = 600, message = "Your note to yourself must be 500 characters or fewer.")
        String noteToSelf
) {
}
