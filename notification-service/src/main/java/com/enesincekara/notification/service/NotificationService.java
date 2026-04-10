package com.enesincekara.notification.service;


import com.enesincekara.notification.dto.EmailRequest;
import com.enesincekara.notification.dto.ResetEmailRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;
    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    @Value("${app.frontend-url}")
    private String frontendUrl;


    public void sendRestEmail(ResetEmailRequest req) {
        String resetLink = frontendUrl + "/reset-password?token=" + req.getToken();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(req.getEmail());
        message.setSubject("Şifre Sıfırlama");
        message.setText(
                "Merhaba,\n\n" +
                        "Şifrenizi sıfırlamak için aşağıdaki linke tıklayın:\n\n" +
                        resetLink + "\n\n" +
                        "Bu link 15 dakika geçerlidir.\n\n" +
                        "Eğer bu isteği siz yapmadıysanız bu maili dikkate almayınız.\n\n" +
                        "İyi günler."
        );

        mailSender.send(message);
        log.info("Şifre sıfırlama maili gönderildi: {}", req.getEmail());

    }
    public void sendPasswordChangedEmail(EmailRequest request) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.getEmail());
        message.setSubject("Şifreniz Değiştirildi");
        message.setText(
                "Merhaba,\n\n" +
                        "Şifreniz başarıyla değiştirildi.\n\n" +
                        "Eğer bu işlemi siz yapmadıysanız hemen bizimle iletişime geçin.\n\n" +
                        "İyi günler."
        );

        mailSender.send(message);
        log.info("Bilgilendirme maili gönderildi: {}", request.getEmail());
    }
}
