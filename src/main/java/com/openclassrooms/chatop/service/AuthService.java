package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.exception.EmailAlreadyUsedException;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration and login of the users.
 */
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
     * @param request the display name of the user, an email not used by another account,
     *                and the password as typed by the user, before hashing
     * @return the token in its compact form, ready to be sent as a Bearer token
     * @throws EmailAlreadyUsedException if an account already uses this email
     */
    @Transactional
    public String register(RegisterRequest request) {
        final String emailTrimmed = request.email().trim();

        if (userRepository.existsByEmail(emailTrimmed)) {
            throw new EmailAlreadyUsedException();
        }

        User user = new User();
        user.setEmail(emailTrimmed);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setName(request.name());
        final User savedUser;
        try {
            savedUser = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // another request registered the same email after the check above
            throw new EmailAlreadyUsedException();
        }

        return jwtService.generateToken(savedUser.getId());
    }

    /**
     * Finds the user by the given email, then generates a token from the user's id and returns it.
     * <p>
     * The email is trimmed before the lookup, and the password is checked against the stored
     * bcrypt hash. Both an unknown email and a wrong password are reported the same way,
     * so that a caller cannot tell which of the two failed.
     *
     * @param request the email of the user and the password as typed, before hashing
     * @return the token in its compact form, ready to be sent as a Bearer token
     * @throws InvalidCredentialsException if no account matches the email address, or if the password does not match
     */
    public String login(LoginRequest request) {
        final String emailTrimmed = request.email().trim();
        User user = userRepository.findByEmail(emailTrimmed).orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return jwtService.generateToken(user.getId());
    }
}
