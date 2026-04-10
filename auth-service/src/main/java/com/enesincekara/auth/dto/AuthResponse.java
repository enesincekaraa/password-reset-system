package com.enesincekara.auth.dto;

import lombok.Getter;

@Getter
public class AuthResponse {

    private String token;
    private String tokenType="Bearer";
    private Long userId;
    private String email;


    public AuthResponse(String token,String email, Long userId) {
        this.token = token;
        this.userId = userId;
        this.email = email;
    };
}
