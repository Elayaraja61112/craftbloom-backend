package com.foreverbloom.controller;

import com.foreverbloom.dto.contact.ContactMessageRequest;
import com.foreverbloom.dto.contact.ContactMessageResponse;
import com.foreverbloom.service.ContactMessageService;
import com.foreverbloom.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
@Tag(name = "Contact", description = "Public contact form submissions")
public class ContactController {

    private final ContactMessageService contactMessageService;

    @PostMapping
    @Operation(summary = "Submit a contact form message")
    public ResponseEntity<ApiResponse<ContactMessageResponse>> submitMessage(
            @Valid @RequestBody ContactMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message received", contactMessageService.submitMessage(request)));
    }
}
