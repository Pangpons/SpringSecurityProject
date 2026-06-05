package com.pangpons.springsecurityproject.services;

import com.pangpons.springsecurityproject.dto.requests.LoginRequest;
import com.pangpons.springsecurityproject.dto.requests.UserCreateRequest;
import com.pangpons.springsecurityproject.dto.requests.UserUpdateRequest;
import com.pangpons.springsecurityproject.entities.UserEntity;
import com.pangpons.springsecurityproject.exceptions.NotFoundException;
import com.pangpons.springsecurityproject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public String register(@NonNull UserCreateRequest request) {
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserEntity.Role.USER);

        userRepository.save(user);

        return "Successfully";
    }

    public String login(@NonNull LoginRequest request) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
        );

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        return jwtService.getToken(authentication);
    }

    @Transactional
    public String updateUserById(UUID id, @NonNull UserUpdateRequest request) {
        return extractUserId(id, userEntity -> {

            Optional.ofNullable(request.getUsername()).ifPresent(userEntity::setUsername);

            if (request.getPassword() != null && !request.getPassword().isBlank()) {
                String encodedPassword = passwordEncoder.encode(request.getNewPassword());
                userEntity.setPassword(encodedPassword);
            }

            userRepository.save(userEntity);

            return "Update successfully";
        });
    }

    private <T> T extractUserId(UUID id, @NonNull Function<UserEntity, T> converter) {
        UserEntity userId = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return converter.apply(userId);
    }
}
