package org.example.backend.controllers;


import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.RegistrationRequestDTO;
import org.example.backend.dtos.UserResponseDto;
import org.example.backend.entities.User;
import org.example.backend.repositories.UserRepository;
import org.example.backend.services.AuthService;
import org.example.backend.services.FileSystemStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/itb-mshop")
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://localhost:5173/"
})
public class AuthController {

    private final AuthService authService;
//    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final FileSystemStorageService fileSystemStorageService;
//    private final JwtService jwtService;

    @PostMapping("/v1/registers")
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

    @GetMapping("/v1/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        try {
            String message = authService.verifyUser(token);
            return ResponseEntity.ok(message);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body("An error occured, or the verification" +
                    "link has expired. Please request a new verification email.");
        }
    }

    // Endpoint /login ยังคงเหมือนเดิม
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
//        // ตรวจสอบ email และ password
//        // ถ้า user ยังไม่ enabled (isEnabled()=false) บรรทัดนี้จะโยน BadCredentialsException ออกมา
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail(),
//                        request.getPassword()
//                )
//        );

        // ถ้าถูกต้อง, ดึงข้อมูล user และสร้าง token
//        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
//        String jwtToken = jwtService.generateToken(user);
//
//        return ResponseEntity.ok(new AuthResponse(jwtToken));
//    }
}