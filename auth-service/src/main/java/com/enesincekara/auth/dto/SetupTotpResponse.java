package com.enesincekara.auth.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SetupTotpResponse {
    /*
     * Base64 formatında QR kod resmi.
     * Frontend bunu <img src="..."> içine koyar.
     * Kullanıcı Google Authenticator ile okur.
     */
    private String qrCodeUri;

    /*
     * Manuel giriş için secret key.
     * Bazı kullanıcılar QR okuyamaz,
     * bu kodu Google Authenticator'a elle girer.
     */
    private String secret;
}
