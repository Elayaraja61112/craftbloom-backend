package com.foreverbloom.dto.contact;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ContactMessageResponse(
        Long id,
        String name,
        String email,
        String phone,
        String subject,
        String body,
        boolean read,
        boolean replied,
        boolean archived,
        String replyText,
        LocalDateTime repliedAt,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt
) {
}
