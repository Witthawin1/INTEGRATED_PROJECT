package org.example.backend.services;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.backend.dtos.RegistrationRequestDTO;
import org.example.backend.dtos.UserDto;
import org.example.backend.entities.User;
import org.example.backend.entities.VerificationToken;
import org.example.backend.repositories.BuyerRepository;
import org.example.backend.repositories.SellerRepository;
import org.example.backend.repositories.UserRepository;
import org.example.backend.repositories.VerificationTokenRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final UserRepository usersRepository;
    private final BuyerRepository buyerRepository;
    private final SellerRepository sellerRepository;
    private final VerificationTokenRepository tokenRepository;


    @Transactional
    public UserDto register(RegistrationRequestDTO req) {
        User user = User
                .nickname(req.getNickname().trim())
                .email(req.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(req.getPassword()))
                .fullname(req.getFullname().trim())
                .status(UserStatus.INACTIVE)
                .build();


        user = usersRepository.save(user);

        if (req.getAccountType() == RegistrationRequestDTO.AccountType.BUYER) {
            buyerRepository.save(Buyer.builder().user(user).build());
        } else {
            if (req.getMobileNumber() == null || req.getBankAccountNumber() == null ||
                    req.getBankName() == null || req.getNationalId() == null) {
                throw new IllegalArgumentException("Missing seller fields");
            }
            sellerRepository.save(Seller.builder()
                    .user(user)
                    .mobileNumber(req.getMobileNumber().trim())
                    .bankAccountNumber(req.getBankAccountNumber().trim())
                    .bankName(req.getBankName().trim())
                    .nationalId(req.getNationalId().trim())
                    .build());
        }

        VerificationToken token = VerificationToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();
        tokenRepository.save(token);


        return UserDto.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .fullname(user.getFullname())
                .status(user.getStatus())
                .build();
    }
}