package org.example.backend.dtos.authDTO;

import lombok.Data;

@Data
public class UserResponseDto {
    private Integer id;
    private String nickname;
    private String email;
    private String fullname;
    private String phoneNumber;
    private Boolean isActive;
    private String userType;
}
