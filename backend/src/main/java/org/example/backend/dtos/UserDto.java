package org.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.io.Serializable;

@Getter
@Setter
public class UserDto  {
    private Integer id;
    private String nickname;
    private String email;
    private String fullname;
    private UserStatus status;
}