package org.example.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RegistrationRequestDTO {
    public enum AccountType { BUYER, SELLER }

    @NotNull
    private AccountType accountType;

    @NotBlank
    @Size(max = 20)
    private String nickname;

    @NotBlank
    @Email
    @Size(max = 40)
    private String email;

    @NotBlank
    @Size(min = 8, max = 100)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).*$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character.")
    private String password;

    @NotBlank
    @Size(min = 4, max = 40)
    private String fullname;

    private String mobileNumber;
    private String bankAccountNumber;
    private String bankName;
    private String nationalId;
}

