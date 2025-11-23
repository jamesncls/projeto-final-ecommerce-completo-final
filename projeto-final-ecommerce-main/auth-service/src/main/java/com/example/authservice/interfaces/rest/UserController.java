package com.example.authservice.interfaces.rest;


import com.example.authservice.application.user.ListUsersHandler;
import com.example.authservice.application.user.RegisterUserHandler;
import com.example.authservice.interfaces.rest.dto.user.RegisterUserRequest;
import com.example.authservice.interfaces.rest.dto.user.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {

    // private final ListUsersHandler listUsersHandler;
    private final RegisterUserHandler registerUserHandler;

    

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        UserResponse created =registerUserHandler.handle(request.name(), request.email(), request.password());

        return ResponseEntity.created(URI.create("/api/auth/users/" + created.id())).body(created);
    }
}
