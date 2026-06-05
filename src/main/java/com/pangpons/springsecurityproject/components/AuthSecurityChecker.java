package com.pangpons.springsecurityproject.components;

import com.pangpons.springsecurityproject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("authSecurity")
@RequiredArgsConstructor
public class AuthSecurityChecker {
    private final UserRepository userRepository;

    public boolean isOwner(Authentication authentication, UUID authId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        String currentUserName = authentication.getName();

        return userRepository.findById(authId)
                .map(userEntity -> userEntity.getUsername().equals(currentUserName))
                .orElse(false);
    }
}
