package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.EmailAlreadyUsedException;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Registers a new user and returns a signed JWT for them.
     * <p>
     * The email is trimmed before use, and the password is stored as a bcrypt hash,
     * never in clear text. The token is generated from the id given by the database.
     *
     * @param name        the display name of the user
     * @param email       the email of the user, which must not be used by another account
     * @param rawPassword the password as typed by the user, before hashing
     * @return the token in its compact form, ready to be sent as a Bearer token
     * @throws EmailAlreadyUsedException if an account already uses this email
     */
    @Transactional
    public String register(String name, String email, String rawPassword) {
        final String emailTrimmed = email.trim();

        if (userRepository.existsByEmail(emailTrimmed)) {
            throw new EmailAlreadyUsedException();
        }

        User user = new User();
        user.setEmail(emailTrimmed);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setName(name);
        final User savedUser = userRepository.save(user);

        return jwtService.generateToken(savedUser.getId());
    }

    /**
     * Finds the user by the given email, then generates a token from the user's id and returns it.
     * <p>
     * The email is trimmed before the lookup, and the password is checked against the stored
     * bcrypt hash. Both an unknown email and a wrong password are reported the same way,
     * so that a caller cannot tell which of the two failed.
     *
     * @param email       the email of the user
     * @param rawPassword the password as typed by the user, before hashing
     * @return the token in its compact form, ready to be sent as a Bearer token
     * @throws InvalidCredentialsException if no account matches the email address, or if the password does not match
     */
    public String login(String email, String rawPassword) {
        final String emailTrimmed = email.trim();
        User user = userRepository.findByEmail(emailTrimmed).orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return jwtService.generateToken(user.getId());
    }
}
