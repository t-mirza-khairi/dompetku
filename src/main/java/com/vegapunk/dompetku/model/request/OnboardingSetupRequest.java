package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.SetupOption;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record OnboardingSetupRequest(
    @NotNull
    SetupOption setupOption
) {
}
