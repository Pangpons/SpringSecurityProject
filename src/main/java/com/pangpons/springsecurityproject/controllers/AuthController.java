package com.pangpons.springsecurityproject.controllers;

import com.pangpons.springsecurityproject.dto.requests.LoginRequest;
import com.pangpons.springsecurityproject.dto.requests.UserCreateRequest;
import com.pangpons.springsecurityproject.dto.requests.UserUpdateRequest;
import com.pangpons.springsecurityproject.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authSecurity.isOwner(authentication, #id)")
    public ResponseEntity<String> update(@PathVariable("id") UUID id, @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(authService.updateUserById(id, request));
    }
}
