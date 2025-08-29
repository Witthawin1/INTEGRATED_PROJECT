package org.example.backend.controllers;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;

import org.example.backend.dtos.AuthenRequestDto;
import org.example.backend.dtos.RegistrationRequestDTO;
import org.example.backend.dtos.UserResponseDto;
import org.example.backend.entities.User;
import org.example.backend.exceptions.BadRequestException;
import org.example.backend.exceptions.UnauthorizedException;
import org.example.backend.repositories.UserRepository;
import org.example.backend.services.AuthService;
import org.example.backend.services.FileSystemStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
//    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final FileSystemStorageService fileSystemStorageService;
//    private final JwtService jwtService;
    private static final String ACCESS_SECRET = "super-secret-key";
    private static final String REFRESH_SECRET = "refresh-secret-key";

    @PostMapping("/itb-mshop/v1/registers")
    public ResponseEntity<?> register(
            @RequestParam(value = "idCardImageFront" ,required = false) MultipartFile fileCardImageFront,
            @RequestParam(value = "idCardImageBack" ,required = false) MultipartFile fileCardImageBack,
            @ModelAttribute RegistrationRequestDTO request) {
        List<MultipartFile> files = Arrays.asList(fileCardImageFront, fileCardImageBack);
        try {
            System.out.println(request.toString());
            UserResponseDto dto =  authService.register(request);
            if (fileCardImageFront != null && fileCardImageBack != null) {
                fileSystemStorageService.store(files,dto.getId(),"users");
            }
            return ResponseEntity.ok().body(dto);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/v2/users/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        try {
            String message = authService.verifyUser(token);
            return ResponseEntity.ok(message);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body("An error occured, or the verification" +
                    "link has expired. Please request a new verification email.");
        }
    }

    @PostMapping(
            value = "/v2/users/authentications",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = "application/hal+json")
    public ResponseEntity<?> authenticate(@RequestBody AuthenRequestDto request) {
        try {
            return ResponseEntity.ok(authService.authenticate(request));
        } catch (BadRequestException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
}



//    public ResponseEntity<AuthenResponseDto> login(@RequestBody AuthenRequestDto request) {
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail(),
//                        request.getPassword()
//                )
//        );
//
//        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
////        String jwtToken = jwtService.generateToken(user);
//        return ResponseEntity.ok(new AuthenResponseDto(jwtToken));
//    }

