package com.toursphere.user;

import com.toursphere.common.exception.BadRequestException;
import com.toursphere.common.exception.ConflictException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.security.CurrentUser;
import com.toursphere.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {

    private static final Set<Role> SELF_REGISTRATION_ROLES =
            EnumSet.of(Role.VISITOR, Role.GUIDE, Role.BUSINESS_OWNER);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUser currentUser;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.currentUser = currentUser;
    }

    @Transactional
    public UserDtos.AuthResponse register(UserDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        Role role = Role.VISITOR;
        if (request.requestedRole() != null && !request.requestedRole().isBlank()) {
            try {
                role = Role.valueOf(request.requestedRole().trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Unknown role: " + request.requestedRole());
            }
            if (!SELF_REGISTRATION_ROLES.contains(role)) {
                throw new BadRequestException("Role " + role + " cannot be self-assigned");
            }
        }
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .phone(request.phone())
                .enabled(true)
                .roles(EnumSet.of(role))
                .build();
        userRepository.save(user);
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserDtos.AuthResponse login(UserDtos.LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserDtos.UserDto me() {
        return UserDtos.UserDto.from(currentUser.require());
    }

    private UserDtos.AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(user);
        return new UserDtos.AuthResponse(token, "Bearer", jwtService.getTtlSeconds(),
                UserDtos.UserDto.from(user));
    }
}
