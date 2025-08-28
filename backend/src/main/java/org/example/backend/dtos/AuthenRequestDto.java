package org.example.backend.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthenRequestDto {
    private String email;
    private String password;
}
