package com.ramshiv.ecommerce.service;

import com.ramshiv.ecommerce.dto.AuthResponse;
import com.ramshiv.ecommerce.dto.LoginRequest;
import com.ramshiv.ecommerce.dto.RegisterRequest;
import com.ramshiv.ecommerce.entity.Address;
import com.ramshiv.ecommerce.entity.Role;
import com.ramshiv.ecommerce.entity.User;
import com.ramshiv.ecommerce.exception.DuplicateResourceException;
import com.ramshiv.ecommerce.exception.ResourceNotFoundException;
import com.ramshiv.ecommerce.repository.UserRepository;
import com.ramshiv.ecommerce.security.CustomUserDetailsService;
import com.ramshiv.ecommerce.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Address address = null;
        if (request.getStreet() != null) {
            address = Address.builder()
                    .street(request.getStreet())
                    .city(request.getCity())
                    .state(request.getState())
                    .pincode(request.getPincode())
                    .build();
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .address(address)
                .build();

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails, user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails, user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
