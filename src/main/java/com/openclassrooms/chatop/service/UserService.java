package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.UserNotFoundException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic related to users.
 */
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Retrieves a user by its identifier.
     *
     * @param userId the identifier of the user
     * @return the matching user
     * @throws UserNotFoundException if no user has this identifier
     */
    @Transactional(readOnly = true)
    public User getUser(Integer userId) {
        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }
}
