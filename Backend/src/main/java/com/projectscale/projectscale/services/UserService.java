package com.projectscale.projectscale.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.projectscale.projectscale.dto.*;
import com.projectscale.projectscale.entity.*;
import com.projectscale.projectscale.repository.UserRepository;
import com.projectscale.projectscale.exception.ResourceNotFoundException;
import com.projectscale.projectscale.exception.DuplicateResourceException;
import com.projectscale.projectscale.util.PaginationHelper;
import java.util.Set;
@Service
public class UserService {
    private static final Set<String> USER_SORT_FIELDS =
            Set.of("id", "username", "email", "role", "createdAt");

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final AccountCreationService accountCreationService;

    public UserService(UserRepository repo, PasswordEncoder passwordEncoder, AccountCreationService accountCreationService) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder; // Constructor injection of the repository and password encoder
        this.accountCreationService = accountCreationService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createUser(CreateUserRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        String email = request.getEmail().trim().toLowerCase();
        String rawPassword = request.getPassword();
        User user = accountCreationService.createAccount(username, email, rawPassword, UserRole.SECOND_CLASS); // Default role
        return toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public UserResponse getUserById(Long id) {
        User user = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getAllUsers(int page, int size, String sortBy, String sortDirection) {
        Pageable pageable = PaginationHelper.createPageable(
                page, size, sortBy, sortDirection, "id", USER_SORT_FIELDS, 100);
        return repo.findAll(pageable).map(this::toUserResponse);
    }

    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public UserResponse updateUser(Long id, UpdateUserRequest updatedUser) {
        User user = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (updatedUser.getUsername() != null && !updatedUser.getUsername().trim().isEmpty()) {
            String normalizedUsername = updatedUser.getUsername().trim().toLowerCase();
            if (isExistingUsername(normalizedUsername, id)) {
                throw new DuplicateResourceException("Username already exists.");
            }
            user.setUsername(normalizedUsername);
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().trim().isEmpty()) {
            String normalizedEmail = updatedUser.getEmail().trim().toLowerCase();
            if (isExistingEmail(normalizedEmail, id)) {
                throw new DuplicateResourceException("Email already exists.");
            }
            user.setEmail(normalizedEmail);
        }

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().trim().isEmpty()) {
            String normalizedPassword = updatedUser.getPassword();
            if (normalizedPassword.length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters long.");
            }
            user.setPasswordHash(passwordEncoder.encode(normalizedPassword));
        }

        return toUserResponse(repo.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("User not found.");
        }
        repo.deleteById(id);
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole() != null ? user.getRole().name() : null);
        return response;
    }

    private boolean isExistingUsername(String username, Long currentUserId) {
        return repo.findByUsername(username)
                .map(existing -> !existing.getId().equals(currentUserId))
                .orElse(false);
    }
    private boolean isExistingEmail(String email, Long currentUserId) {
        return repo.findByEmail(email)
                .map(existing -> !existing.getId().equals(currentUserId))
                .orElse(false);
    }

    
}
