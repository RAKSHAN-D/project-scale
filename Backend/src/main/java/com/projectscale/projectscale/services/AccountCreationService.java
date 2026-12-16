package com.projectscale.projectscale.services;
import java.util.Locale;
import org.springframework.stereotype.Service;
import com.projectscale.projectscale.entity.User;
import com.projectscale.projectscale.entity.UserRole;
import com.projectscale.projectscale.repository.UserRepository;
import com.projectscale.projectscale.exception.DuplicateResourceException;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AccountCreationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountCreationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createAccount(String username, String email, String password, UserRole role) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists");
        }
         String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
         String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.SECOND_CLASS); // Default role

        return userRepository.save(user);
    }
}
