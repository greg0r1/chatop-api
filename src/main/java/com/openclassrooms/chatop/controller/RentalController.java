package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.ConfirmationResponse;
import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.RentalUpdateRequest;
import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing the rental routes.
 */
@SecurityRequirement(name = "bearerAuth")
@RestController
public class RentalController {
    private static final String RENTAL_CREATED = "Rental created !";
    private static final String RENTAL_UPDATED = "Rental updated !";
    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /**
     * Returns all the rentals (GET "/api/rentals").
     * <p>
     * Responds with 200 on success, or 401 if the token is missing or invalid.
     *
     * @return the rentals wrapped in a "rentals" field, with an empty list if there are none
     */
    @Operation(summary = "Retourner toutes les locations",
            description = "Retourne l'ensemble des locations.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des locations"),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
    })
    @GetMapping(ApiRoutes.Rentals.ROOT)
    public RentalsResponse getRentals() {
        List<RentalResponse> rentals = rentalService.getAll().stream().map(RentalResponse::from).toList();
        return new RentalsResponse(rentals);
    }

    /**
     * Returns a rental by its identifier (GET "/api/rentals/{id}").
     * <p>
     * Responds with 200 on success, 401 if the token is missing or invalid,
     * or 404 if no rental has this identifier.
     *
     * @param id the identifier of the rental
     * @return the rental
     */
    @Operation(summary = "Retourner une location par son identifiant",
            description = "Retourne une location à partir de son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Location retournée"),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
            @ApiResponse(responseCode = "404", description = "Location introuvable", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(ApiRoutes.Rentals.BY_ID)
    public RentalResponse getRental(@PathVariable int id) {
        return RentalResponse.from(rentalService.getRental(id));
    }

    /**
     * Creates a rental (POST "/api/rentals"), sent as multipart form data.
     * <p>
     * The owner is the authenticated user. Responds with 200 on success,
     * 400 if the request or the picture is invalid, 401 if the token is missing or invalid, 413 if image is too large
     * or 500 if the picture cannot be stored.
     *
     * @param jwt     the validated JWT of the current request, injected by Spring Security
     * @param request the name, surface, price, description and picture of the rental
     * @return a confirmation message
     */
    @Operation(summary = "Créer une location",
            description = "Crée une location et retourne un message de confirmation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Location enregistrée"),
            @ApiResponse(responseCode = "400", description = "Champ manquant ou invalide",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
            @ApiResponse(responseCode = "500", description = "Échec de stockage de l'image", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "Image trop volumineuse", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = ApiRoutes.Rentals.ROOT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ConfirmationResponse createRental(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute RentalRequest request) {
        int ownerId = Integer.parseInt(jwt.getSubject());
        rentalService.createRental(request.name(), request.surface(), request.price(), request.description(), request.picture(), ownerId);
        return new ConfirmationResponse(RENTAL_CREATED);
    }

    /**
     * Updates a rental (PUT "/api/rentals/{id}"), sent as multipart form data.
     * <p>
     * Only the owner can update a rental. Responds with 200 on success, 400 if the request is invalid,
     * 401 if the token is missing or invalid, 403 if the user does not own the rental,
     * or 404 if no rental has this identifier.
     *
     * @param id      the identifier of the rental
     * @param jwt     the validated JWT of the current request, injected by Spring Security
     * @param request the new name, surface, price and description of the rental
     * @return a confirmation message
     */
    @Operation(summary = "Mettre à jour une location par son identifiant",
            description = "Met à jour une location à partir de son identifiant et retourne un message de confirmation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Location mise à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré", content = @Content),
            @ApiResponse(responseCode = "403", description = "L'utilisateur n'est pas le propriétaire de la location", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Aucune location ne possède cet identifiant", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping(value = ApiRoutes.Rentals.BY_ID, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ConfirmationResponse updateRental(@PathVariable int id, @AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute RentalUpdateRequest request) {
        int userId = Integer.parseInt(jwt.getSubject());
        rentalService.updateRental(id, request.name(), request.surface(), request.price(), request.description(), userId);
        return new ConfirmationResponse(RENTAL_UPDATED);
    }
}
