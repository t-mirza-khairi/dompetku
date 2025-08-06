package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.request.TokenRefreshRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.AuthResponse;
import com.vegapunk.dompetku.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshAuthenticationToken(
        @Valid @RequestBody TokenRefreshRequest request
    ) {
        return ResponseEntity.ok(refreshTokenService.rotate(request.refreshToken()));
    }
}
