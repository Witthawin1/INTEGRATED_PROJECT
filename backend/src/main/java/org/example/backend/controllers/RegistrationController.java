package org.example.backend.controllers;


import jakarta.validation.Valid;
import org.example.backend.services.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class RegistrationController {

    private final RegistrationService registrationService;


    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody @Valid RegistrationRequest request) {
        UserResponse created = registrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
}
