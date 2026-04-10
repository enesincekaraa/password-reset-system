package com.enesincekara.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResetEmailRequest {
    private String email;
    private String token;
}
