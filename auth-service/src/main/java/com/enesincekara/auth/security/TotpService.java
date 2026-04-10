package com.enesincekara.auth.security;

import dev.samstevens.totp.code.*;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static dev.samstevens.totp.util.Utils.getDataUriForImage;

@Service
@Slf4j
public class TotpService {

    /*
     * Secret key üret.
     *
     * DefaultSecretGenerator → rastgele güçlü anahtar üretir.
     * Örnek çıktı: "JBSWY3DPEHPK3PXP"
     * Base32 formatında 16 karakter.
     *
     * Bu anahtar:
     * 1. DB'de users.totp_secret kolonuna kaydedilir
     * 2. QR kod içine gömülür
     * 3. Google Authenticator okur ve saklar
     */
    public String generateSecret() {
        SecretGenerator generator = new DefaultSecretGenerator();
        return generator.generate();
    }

    /*
     * QR kod üret.
     *
     * Google Authenticator QR kodu okuyunca ne görür?
     * otpauth://totp/AppName:email?secret=JBSWY3D&issuer=AppName
     *
     * Bu URL içinde:
     * - issuer  → uygulama adı (Google Authenticator'da görünür)
     * - label   → kullanıcı emaili
     * - secret  → gizli anahtar
     *
     * Döndürdüğümüz değer base64 data URI:
     * "data:image/png;base64,iVBORw0KGgo..."
     * Frontend bunu direkt <img src="..."> içine koyabilir.
     */
    public String generateQrCodeUri(String secret, String email) {
        QrData data = new QrData.Builder()
                .label(email)
                .secret(secret)
                .issuer("PasswordResetSystem")
                .algorithm(HashingAlgorithm.SHA1)
                .digits(6)       // 6 haneli kod
                .period(30)      // her 30 saniyede yenilenir
                .build();

        QrGenerator generator = new ZxingPngQrGenerator();

        try {
            byte[] imageData = generator.generate(data);
            String mimeType = generator.getImageMimeType();

            /*
             * getDataUriForImage → byte array'i
             * "data:image/png;base64,..." formatına çevirir.
             * Frontend direkt kullanabilir.
             */
            return getDataUriForImage(imageData, mimeType);

        } catch (QrGenerationException e) {
            log.error("QR kod üretilemedi: {}", e.getMessage());
            throw new RuntimeException("QR kod üretilemedi");
        }
    }

    /*
     * Kodu doğrula.
     *
     * Kullanıcı Google Authenticator'dan gördüğü
     * 6 haneli kodu giriyor. Biz de:
     * 1. Aynı secret key'i alıyoruz
     * 2. Aynı algoritmayı çalıştırıyoruz
     * 3. Şu anki zaman dilimine bakıyoruz
     * 4. Ürettiğimiz kod kullanıcınınkiyle eşleşiyor mu?
     *
     * window = 1 → 30 saniye öncesi ve sonrasını da kabul et.
     * Telefon saati sunucuyla tam eşleşmeyebilir,
     * bu yüzden küçük bir tolerans veriyoruz.
     */
    public boolean verifyCode(String secret, String code) {
        TimeProvider timeProvider = new SystemTimeProvider();
        CodeGenerator codeGenerator = new DefaultCodeGenerator();
        CodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, timeProvider);

        /*
         * DefaultCodeVerifier içinde window=1 varsayılan.
         * Yani şu anki + önceki + sonraki periyodu kontrol eder.
         * Toplam 90 saniyelik tolerans.
         */
        return verifier.isValidCode(secret, code);
    }
}