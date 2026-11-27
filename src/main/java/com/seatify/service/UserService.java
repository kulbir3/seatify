package com.seatify.service;

import com.seatify.entity.User;
import com.seatify.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.validator.routines.EmailValidator;

import java.util.Locale;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }
    @Transactional
    public void registerUser(String name, String email, String password) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter your full name."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter your email address."
            );
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.length() > 100 ||
                !EmailValidator.getInstance().isValid(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (userRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "This email is already associated with an account. Try logging in instead."
            );
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter a password."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Your password must contain at least 8 characters."
            );
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.USER);

        userRepo.save(user);
    }
}
