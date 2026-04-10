package com.enesincekara.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdatePasswordRequest {

    @NotNull(message = "userId boş olamaz")
    private Long userId;

    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 8, max = 50)
    private String newPassword;
}
