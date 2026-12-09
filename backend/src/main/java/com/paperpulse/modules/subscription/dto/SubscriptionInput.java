package com.paperpulse.modules.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SubscriptionInput(
    @NotBlank @Size(max = 80) String name,
    List<@Size(max = 40) String> categories,
    List<@Size(max = 80) String> keywords,
    String frequency,
    boolean enabled) {}
