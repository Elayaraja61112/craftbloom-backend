package com.foreverbloom.dto.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactMessageReplyRequest(
        @NotBlank(message = "A reply is required")
        @Size(max = 2000, message = "Reply must not exceed 2000 characters")
        String replyText
) {
}
