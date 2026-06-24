package com.polinema.productcatalog.controller;

import com.polinema.productcatalog.dto.response.ApiResponse;
import com.polinema.productcatalog.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error("Username atau password salah.", Map.of("errorCode", "UNAUTHORIZED")));
        }

        UserDetails user = userDetailsService.loadUserByUsername(username);
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return ResponseEntity.ok(ApiResponse.success("Login berhasil", Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer",
                "expiresIn", 1800
        )));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Refresh token tidak boleh kosong.", Map.of("errorCode", "UNAUTHORIZED")));
        }
        try {
            String username = jwtService.extractUsername(refreshToken);
            UserDetails user = userDetailsService.loadUserByUsername(username);
            if (!jwtService.isTokenValid(refreshToken, user)) {
                return ResponseEntity.status(401)
                        .body(ApiResponse.error("Refresh token tidak valid.", Map.of("errorCode", "UNAUTHORIZED")));
            }
            String newAccess = jwtService.generateAccessToken(user);
            String newRefresh = jwtService.generateRefreshToken(user);
            return ResponseEntity.ok(ApiResponse.success("Refresh token berhasil", Map.of(
                    "accessToken", newAccess,
                    "refreshToken", newRefresh,
                    "tokenType", "Bearer",
                    "expiresIn", 1800
            )));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Refresh token expired atau tidak valid.", Map.of("errorCode", "UNAUTHORIZED")));
        }
    }
}
