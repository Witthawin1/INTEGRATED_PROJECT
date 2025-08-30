package org.example.backend.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.authDTO.AuthenRequestDto;
import org.example.backend.dtos.authDTO.AuthenResponseDto;
import org.example.backend.dtos.authDTO.RegistrationRequestDTO;
import org.example.backend.dtos.authDTO.UserResponseDto;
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
import org.example.backend.utils.JwtUtils;
import org.example.backend.utils.TokenType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.Map;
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

    private final AuthenticationManager authenticationManager;
    private final JwtUserDetailsService jwtUserDetailsService;
    @Autowired
    private JwtUtils jwtUtils;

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

        try {
            emailService.sendVerificationEmail(
                    user.getEmail(),
                    tokenString
            );
        } catch (MessagingException e) {
            System.err.println("Failed to send verification email: " + e.getMessage());
        }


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

    public Map<String, Object> authenticate(AuthenRequestDto user) {

        UsernamePasswordAuthenticationToken upat = new UsernamePasswordAuthenticationToken(
                user.getEmail() , user.getPassword()
        );

        authenticationManager.authenticate(upat);
        UserDetails userDetails = jwtUserDetailsService
                .loadUserByUsername(user.getEmail());


        long refreshTokenAgeInMinute = 8 * 60 * 60 * 1000;

       return Map.of(
               "access_token" , jwtUtils.generateToken(userDetails)
               , "refresh_token", jwtUtils.generateToken(
                       userDetails, refreshTokenAgeInMinute, TokenType.REFRESH_TOKEN)
       );


    }

    public Map<String, Object> refreshToken(String refreshToken) {
        jwtUtils.verifyToken(refreshToken);
        Map<String, Object> claims = jwtUtils.getJWTClaimsSet(refreshToken);
        jwtUtils.isExpired(claims);
        if (!jwtUtils.isValidClaims(claims) || !"REFRESH_TOKEN".equals(claims.get("typ"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }

        UserDetails userDetails = jwtUserDetailsService.loadUserById((Integer) claims.get("uid"));
        return Map.of("access_token", jwtUtils.generateToken(userDetails));
    }
}

