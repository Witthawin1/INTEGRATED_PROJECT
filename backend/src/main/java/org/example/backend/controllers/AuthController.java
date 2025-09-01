package org.example.backend.controllers;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.dtos.authDTO.AuthenRequestDto;
import org.example.backend.dtos.authDTO.RegistrationRequestDTO;
import org.example.backend.dtos.authDTO.UserResponseDto;
import org.example.backend.dtos.saleItemDTO.SaleItemDetailDTO;
import org.example.backend.entities.User;
import org.example.backend.exceptions.BadRequestException;
import org.example.backend.exceptions.UnauthorizedException;
import org.example.backend.repositories.UserRepository;
import org.example.backend.services.AuthService;
import org.example.backend.services.FileSystemStorageService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    @Autowired
    private ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final FileSystemStorageService fileSystemStorageService;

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

    @GetMapping("/itb-mshop/v2/users/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        try {
            String message = authService.verifyUser(token);
            return ResponseEntity.ok(message);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body("An error occured, or the verification" +
                    "link has expired. Please request a new verification email.");
        }
    }
    @GetMapping("/v2/users/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Integer id) {
        User user = authService.getAccountById(id);
        UserResponseDto dto = modelMapper.map(user, UserResponseDto.class);
        return ResponseEntity.ok(dto);
    }

//    @PostMapping("/v2/users/authentications")
//    public ResponseEntity<?> authenticate(@RequestBody AuthenRequestDto request) {
//        try {
//            return ResponseEntity.ok(authService.authenticate(request));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(Map.of(
//                            "message", "Unauthorized",
//                            "status", 401,
//                            "path", "/v2/login"));
//        }
//
//    }

    @PostMapping("/itb-mshop/v2/users/authentications")
    public ResponseEntity<?> authenticate(@Valid @RequestBody AuthenRequestDto request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }


    @PostMapping("/itb-mshop/v2/users/refresh-token")
    public ResponseEntity<Object> refreshToken(
            @RequestHeader("x-refresh-token") String refreshToken) {
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

//    @PostMapping("/v2/users//refresh-token")
//    public ResponseEntity<Object> refreshToken(
//            @RequestHeader("x-refresh-token") String refreshToken) {
//        return ResponseEntity.ok(userService.refreshToken(refreshToken));
//    }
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

