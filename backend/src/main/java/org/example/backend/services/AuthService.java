package org.example.backend.services;

import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.RegisterRequestDTO;
import org.example.backend.entities.User;
import org.example.backend.entities.VerificationToken;
import org.example.backend.repositories.UserRepository;
import org.example.backend.repositories.VerificationTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    @Transactional
    public void register(RegisterRequestDTO request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }

        User user = new User();
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setFullname(request.getFullname());
        user.setPassword(request.getPassword());
        userRepository.save(user);

        // สร้างและบันทึก Verification Token
        String tokenString = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken(tokenString, user);
        tokenRepository.save(verificationToken);

        // ส่งอีเมลยืนยัน
        emailService.sendVerificationEmail(user.getEmail(), tokenString);
    }

    public String verifyUser(String token) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalStateException("Invalid verification token."));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(verificationToken);
            throw new IllegalStateException("Verification link has expired. Please request a new one.");
        }

        User user = verificationToken.getUser();
        user.setStatus("ACTIVE");
        userRepository.save(user);

        tokenRepository.delete(verificationToken);

        return "Your account has been successfully activated.";
    }
}
