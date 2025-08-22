package org.example.backend.dtos;

// package com.example.yourapp.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {

    private String nickname;

    private String email;

    private String password;

    private String fullname;
}