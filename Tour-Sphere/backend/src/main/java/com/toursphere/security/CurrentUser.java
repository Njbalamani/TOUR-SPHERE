package com.toursphere.security;

import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.user.User;
import com.toursphere.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> optional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal() instanceof String) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName());
    }

    public User require() {
        return optional().orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    public Long id() {
        return require().getId();
    }
}
