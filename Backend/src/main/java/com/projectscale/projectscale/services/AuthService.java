package com.projectscale.projectscale.services;

import com.projectscale.projectscale.entity.*;
import com.projectscale.projectscale.dto.*;
import com.projectscale.projectscale.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.projectscale.projectscale.auth.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

  @Service
public class AuthService  {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final AccountCreationService accountCreationService;
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authManager, JwtUtil jwtUtil, AccountCreationService accountCreationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.accountCreationService = accountCreationService;
    } 
    public SignupResponse signup(SignupRequest request) {
        
        User user = accountCreationService.createAccount(request.getUsername(), request.getEmail(), request.getPassword(), UserRole.SECOND_CLASS); // Default role
        return toSignupResponse(user);
    }

    private SignupResponse toSignupResponse(User user) {
        SignupResponse response = new SignupResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole() != null ? user.getRole().name() : null);
        return response;
    }

    public LoginResponse login(LoginRequest request) {
       authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
      User user = userRepository.findByUsername(request.getUsername())
        .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        return new LoginResponse(jwtUtil.generateToken(user));
    }

    public String logout() {
        // Add any additional logout logic here
        // Invalidate the token on the client side (e.g., remove it from local storage)
        return "Logged out successfully";
    }

}
