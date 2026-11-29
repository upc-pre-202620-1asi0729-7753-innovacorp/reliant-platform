package com.innovacorp.reliant.platform.notifications.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "SubscribeToNewsletterRequest", example = "{\"email\": \"visitor@example.com\", \"source\": \"landing-page\"}")
public record SubscribeToNewsletterResource(
        @NotBlank(message = "{validation.not-blank}") @Email(message = "{validation.email}") String email,
        @Schema(description = "Where the subscription came from; defaults to landing-page", nullable = true) String source
) {
}
