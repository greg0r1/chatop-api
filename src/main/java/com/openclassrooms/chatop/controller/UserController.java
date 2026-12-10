package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the user routes.
 */
@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns a user by its identifier (GET "/api/user/{id}").
     * <p>
     * Responds with 200 on success, 401 if the token is missing or invalid,
     * or 404 if no user has this identifier.
     *
     * @param id the identifier of the user
     * @return the public view of the user, without the password
     */
    @Operation(summary = "Récupérer un utilisateur par son identifiant", description = "Retourne les informations publiques de l'utilisateur, sans son mot de passe.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Retourne l'utilisateur"),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping(ApiRoutes.Users.BY_ID)
    public UserResponse getUser(@PathVariable int id) {
        return UserResponse.from(userService.getUser(id));
    }
}
