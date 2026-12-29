package com.crypto.user.dto;

import com.crypto.user.model.Currency;
import jakarta.validation.constraints.NotNull;

public record UpdatePreferencesRequest(

        @NotNull(message = "Preferred currency is required")
        Currency preferredCurrency,

        @NotNull(message = "Email notification preference is required")
        Boolean emailNotificationsEnabled

) {
}