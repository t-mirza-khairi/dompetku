package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.OnboardingSetupRequest;
import com.vegapunk.dompetku.service.OnBoardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/onboarding/setup")
public class OnbordingSetupController {

    private final OnBoardingService onBoardingService;

    @PostMapping
    public ResponseEntity<String> onboardingSetup(
        @RequestBody @Valid OnboardingSetupRequest request,
        @AuthenticationPrincipal User user
        ){
        return ResponseEntity.ok(onBoardingService.onboardingSetup(request, user));
    }
}
