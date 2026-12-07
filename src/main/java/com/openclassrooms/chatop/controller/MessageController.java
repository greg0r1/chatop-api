package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.ConfirmationResponse;
import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the message routes.
 */
@RestController
public class MessageController {
    private final MessageService messageService;
    private static final String MESSAGE_SENT = "Message send with success";

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Sends a message to the owner of a rental (POST "/api/messages").
     * <p>
     * The sender is the authenticated user. Responds with 200 on success,
     * 400 if the request body is invalid, 401 if the token is missing or invalid,
     * or 404 if the rental does not exist.
     *
     * @param jwt     the validated JWT of the current request, injected by Spring Security
     * @param request the identifier of the rental and the content of the message
     * @return a confirmation message
     */
    @PostMapping(ApiRoutes.Messages.ROOT)
    public ConfirmationResponse postMessage(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MessageRequest request) {
        Integer userId = Integer.parseInt(jwt.getSubject());
        messageService.postMessage(request.rentalId(), userId, request.message());

        return new ConfirmationResponse(MESSAGE_SENT);
    }
}
