package org.example.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthenResponseDto {
    private String access_token;
    private String refresh_token;
}
