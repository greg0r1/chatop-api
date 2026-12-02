package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.EmailAlreadyUsedException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String name, String email, String rawPassword) {
        final String emailTrimmed = email.trim();

        if (userRepository.existsByEmail(emailTrimmed)) {
            throw new EmailAlreadyUsedException();
        }

        User user = new User();
        user.setEmail(emailTrimmed);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setName(name);

        return userRepository.save(user);
    }
}
