package com.crypto.trader.service;

import com.crypto.trader.entity.User;
import com.crypto.trader.repository.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    private final SecureRandom random = new SecureRandom();

    public User registerUser(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        String hashedPassword = hashPassword(password);
        User user = new User(username, hashedPassword, email);

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", username);
        return savedUser;
    }

    public Optional<User> authenticateUser(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (verifyPassword(password, user.getPasswordHash())) {
                user.setLastLogin(LocalDateTime.now());
                userRepository.save(user);
                logger.info("User authenticated successfully: {}", username);
                return Optional.of(user);
            }
        }

        logger.warn("Failed authentication attempt for user: {}", username);
        return Optional.empty();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void changePassword(String username, String oldPassword, String newPassword) {
        Optional<User> userOpt = authenticateUser(username, oldPassword);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String hashedNewPassword = hashPassword(newPassword);
            user.setPasswordHash(hashedNewPassword);
            userRepository.save(user);
            logger.info("Password changed successfully for user: {}", username);
        } else {
            throw new RuntimeException("Invalid current password");
        }
    }

    public void updateUserProfile(String username, String email) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEmail(email);
            userRepository.save(user);
            logger.info("Profile updated for user: {}", username);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    private String hashPassword(String password) {
        try {
            // Generate salt
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            // Create hash
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());

            // Combine salt and hash
            byte[] combined = new byte[salt.length + hashedPassword.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(hashedPassword, 0, combined, salt.length, hashedPassword.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    private boolean verifyPassword(String password, String storedHash) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);

            // Extract salt
            byte[] salt = new byte[16];
            System.arraycopy(combined, 0, salt, 0, 16);

            // Extract stored hash
            byte[] storedPasswordHash = new byte[combined.length - 16];
            System.arraycopy(combined, 16, storedPasswordHash, 0, storedPasswordHash.length);

            // Hash input password with same salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] inputPasswordHash = md.digest(password.getBytes());

            // Compare hashes
            return MessageDigest.isEqual(inputPasswordHash, storedPasswordHash);
        } catch (Exception e) {
            return false;
        }
    }
}