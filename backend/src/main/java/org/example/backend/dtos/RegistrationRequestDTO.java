package org.example.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    private String password;

    @NotBlank
    @Size(min = 4, max = 40)
    private String fullname;

    private String mobileNumber;
    private String bankAccountNumber;
    private String bankName;
    private String nationalId;
}

