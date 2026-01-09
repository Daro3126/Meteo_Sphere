package project.meteo_sphere.controllers;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.model.services.AuthService;
import project.meteo_sphere.repositories.TokenRepository;

/**
 * Handles authentication endpoints:
 * - /register: create a new utilisateur and return JWT
 * - /login: authenticate utilisateur and return JWT
 * - /logout: revoke the JWT so it can no longer be used
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenRepository tokenRepository;

    // Register a new utilisateur
    @Operation(summary = "Register a new utilisateur")
    @PostMapping("/register")
    public String register(@RequestBody Utilisateur utilisateur) {
        return authService.register(utilisateur);
    }

    // Login utilisateur and return JWT
    @Operation(summary = "ogin utilisateur and return JWT")
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return authService.login(request.mail, request.motDePasse);
    }

    // Logout utilisateur by revoking the token
    @Operation(summary = "Logout utilisateur by revoking the token")
    @PostMapping("/logout")
    public String logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        tokenRepository.findByToken(token).ifPresent(t -> {
            t.setRevoked(true);
            tokenRepository.save(t);
        });
        return "Successfully logged out. :)";
    }

    // Simple DTO for login request
    @Data
    static class LoginRequest {
        private String mail;
        private String motDePasse;
    }
}
