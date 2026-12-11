package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.TokenResponse;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the authentication routes under "/api/auth":
 * account creation, login and retrieval of the authenticated user.
 */
@RestController
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    /**
     * Creates a user account (POST "/api/auth/register") and returns a signed JWT for it.
     * <p>
     * Responds with 200 on success, 400 if the request body is invalid,
     * or 409 if the email is already used by another account.
     *
     * @param request the name, email and password of the user to create
     * @return the JWT to send back as a Bearer token in the Authorization header
     */
    @Operation(summary = "Créer un compte utilisateur",
            description = "Crée le compte et retourne un token JWT à utiliser dans l'en-tête Authorization (Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compte créé, token retourné"),
            @ApiResponse(responseCode = "400", description = "Champ invalide", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(ApiRoutes.Auth.REGISTER)
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        final String token = authService.register(request.name(), request.email(), request.password());
        return new TokenResponse(token);
    }

    /**
     * Authenticates a user (POST "/api/auth/login") and returns a signed JWT for them.
     * <p>
     * Responds with 200 on success, 401 if the email or the password is wrong,
     * or 400 if the request body is invalid.
     *
     * @param request the email and password of the user
     * @return the JWT to send back as a Bearer token in the Authorization header
     */
    @Operation(summary = "Authentifier un utilisateur",
            description = "Vérifie l'email et le mot de passe, puis retourne un token JWT valable 24 heures.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentification réussie, token retourné"),
            @ApiResponse(responseCode = "400", description = "Champ invalide ou manquant", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(ApiRoutes.Auth.LOGIN)
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        final String token = authService.login(request.email(), request.password());
        return new TokenResponse(token);
    }

    /**
     * Returns the authenticated user (GET "/api/auth/me").
     * <p>
     * The user is identified by the subject of the JWT sent in the Authorization header.
     * Responds with 200 on success, 401 if the token is missing or invalid, or 404 if the user is not found (account deleted).
     *
     * @param jwt the validated JWT of the current request, injected by Spring Security
     * @return the public view of the user, without the password
     */
    @Operation(summary = "Récupérer l'utilisateur connecté",
            description = "Retourne les informations de l'utilisateur identifié par le token JWT, sans son mot de passe.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur retourné"),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable (compte supprimé)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(ApiRoutes.Auth.ME)
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        int id = Integer.parseInt(jwt.getSubject());
        return UserResponse.from(userService.getUser(id));
    }
}
