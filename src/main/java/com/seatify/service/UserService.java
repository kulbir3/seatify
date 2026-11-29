package com.seatify.service;

import com.seatify.entity.User;
import com.seatify.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.validator.routines.EmailValidator;

import java.util.Locale;
import java.util.List;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo,
                       PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Transactional
    public void updateUserRole(
            Long userId,
            User.Role newRole,
            String currentAdminEmail) {

        if (newRole == null) {
            throw new IllegalArgumentException(
                    "Please select a valid role.");
        }

        User user = userRepo.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found."));

        boolean isCurrentAdmin =
                user.getEmail().equalsIgnoreCase(currentAdminEmail);

        if (isCurrentAdmin && newRole != User.Role.ADMIN) {
            throw new IllegalArgumentException(
                    "You cannot remove your own admin access.");
        }

        if (user.getRole() == User.Role.ADMIN
                && newRole == User.Role.USER
                && userRepo.countByRole(User.Role.ADMIN) <= 1) {

            throw new IllegalArgumentException(
                    "The last admin account cannot be demoted.");
        }

        user.setRole(newRole);
        userRepo.save(user);
    }

    @Transactional
    public void registerUser(
            String name,
            String email,
            String password) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter your full name.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter your email address.");
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.length() > 100 ||
                !EmailValidator.getInstance()
                        .isValid(normalizedEmail)) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        if (userRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "This email is already associated with an account. Try logging in instead.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter a password.");
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Your password must contain at least 8 characters.");
        }

        User user = new User();

        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));

        user.setRole(User.Role.USER);

        userRepo.save(user);
    }
}