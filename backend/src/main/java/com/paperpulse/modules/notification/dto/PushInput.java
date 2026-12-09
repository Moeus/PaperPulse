package com.paperpulse.modules.notification.dto;

import jakarta.validation.constraints.NotBlank;

public record PushInput(
    @NotBlank String endpoint, @NotBlank String p256dh, @NotBlank String auth) {}
