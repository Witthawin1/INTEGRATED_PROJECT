package org.example.backend.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.AuthenRequestDto;
import org.example.backend.dtos.AuthenResponseDto;
import org.example.backend.dtos.RegistrationRequestDTO;
import org.example.backend.dtos.UserResponseDto;
import org.example.backend.entities.Buyer;
import org.example.backend.entities.Seller;
import org.example.backend.entities.User;
import org.example.backend.entities.VerificationToken;
import org.example.backend.exceptions.BadRequestException;
import org.example.backend.exceptions.UnauthorizedException;
import org.example.backend.repositories.BuyerRepository;
import org.example.backend.repositories.SellerRepository;
import org.example.backend.repositories.UserRepository;
import org.example.backend.repositories.VerificationTokenRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BuyerRepository buyerRepository;
    private final SellerRepository sellerRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    private static final String ACCESS_SECRET  = "my-super-long-secret-key-for-access-1234567890";
    private static final String REFRESH_SECRET = "my-super-long-secret-key-for-refresh-1234567890";
    @Transactional
    public UserResponseDto register(RegistrationRequestDTO request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }

        User user = new User();
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        UserResponseDto userResponseDto = modelMapper.map(userRepository.save(user), UserResponseDto.class);

        if (request.getUserType() == RegistrationRequestDTO.AccountType.BUYER) {
            Buyer buyer = new Buyer();
            buyer.setUser(user);
            buyerRepository.save(buyer);
        }
        if (request.getUserType() == RegistrationRequestDTO.AccountType.SELLER) {
            Seller seller = new Seller();
            seller.setUser(user);
            seller.setPhoneNumber(request.getMobileNumber());
            seller.setBankAccount(request.getBankAccount());
            seller.setBankName(request.getBankName());
            seller.setIdCardNumber(request.getIdCardNumber());
            sellerRepository.save(seller);
        }

        String tokenString = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken(tokenString, user);
        tokenRepository.save(verificationToken);

        emailService.sendVerificationEmail(
                user.getEmail(),
                "Verify Your Email",
                "Mobile e-commerce wants to verify your email",
                tokenString
        );

        return userResponseDto;
    }
    public String verifyUser(String token) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalStateException("Invalid verification token."));

        User user = verificationToken.getUser();
        user.setStatus(User.AccountStatus.ACTIVE);
        userRepository.save(user);

        tokenRepository.delete(verificationToken);

        return "Your account has been successfully activated.";
    }

    public AuthenResponseDto authenticate(AuthenRequestDto request) {

        String email = request.getEmail();
        String password = request.getPassword();

        if (email == null || email.isEmpty() || email.length() > 50 || !email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            throw new BadRequestException("Invalid email format or length");
        }

        if (password == null || password.isEmpty() || password.length() > 14) {
            throw new BadRequestException("Invalid password length");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        long accessTokenValidity = 30 * 60 * 1000;
        long refreshTokenValidity = 7 * 24 * 60 * 60 * 1000;

        String accessToken = Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenValidity))
                .signWith(Keys.hmacShaKeyFor(ACCESS_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        String refreshToken = Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenValidity))
                .signWith(Keys.hmacShaKeyFor(REFRESH_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        return new AuthenResponseDto(accessToken, refreshToken);
    }
}

