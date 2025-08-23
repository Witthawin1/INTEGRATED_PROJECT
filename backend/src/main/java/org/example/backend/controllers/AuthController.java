package org.example.backend.controllers;


import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.RegistrationRequestDTO;
import org.example.backend.repositories.UserRepository;
import org.example.backend.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
//    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository; // ใช้สำหรับ login
//    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegistrationRequestDTO request) {
        try {
            System.out.println(request.toString());
            authService.register(request);
            return ResponseEntity.ok("Registration successful. Please check your email for verification link.");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        try {
            String message = authService.verifyUser(token);
            return ResponseEntity.ok(message);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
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