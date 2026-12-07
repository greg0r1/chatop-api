package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.UserService;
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
    @GetMapping(ApiRoutes.Users.BY_ID)
    public UserResponse getUser(@PathVariable Integer id) {
        return UserResponse.from(userService.getById(id));
    }
}
