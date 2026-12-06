package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.TokenResponse;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the authentication routes under "/api/auth":
 * account creation, login and retrieval of the authenticated user.
 */
@RestController
@RequestMapping("/api/auth")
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
     * Responds with 200 on success, or 400 if the request body is invalid
     * or if the email is already used by another account.
     *
     * @param request the name, email and password of the user to create
     * @return the JWT to send back as a Bearer token in the Authorization header
     */
    @PostMapping("/register")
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
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        final String token = authService.login(request.email(), request.password());
        return new TokenResponse(token);
    }

    /**
     * Returns the authenticated user (GET "/api/auth/me").
     * <p>
     * The user is identified by the subject of the JWT sent in the Authorization header.
     * Responds with 200 on success, or 401 if the token is missing or invalid.
     *
     * @param jwt the validated JWT of the current request, injected by Spring Security
     * @return the public view of the user, without the password
     */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        Integer id = Integer.parseInt((jwt.getSubject()));

        return UserResponse.from(userService.getById(id));
    }
}
