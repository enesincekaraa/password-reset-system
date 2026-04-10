package com.enesincekara.user.services;

import com.enesincekara.user.dto.MessageResponse;
import com.enesincekara.user.dto.UpdatePasswordRequest;
import com.enesincekara.user.entity.PasswordHistory;
import com.enesincekara.user.exception.PasswordReusedException;
import com.enesincekara.user.repository.PasswordHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class PasswordHistoryService {
   private final PasswordHistoryRepository passwordHistoryRepository;
   private final BCryptPasswordEncoder passwordEncoder;

    public PasswordHistoryService(PasswordHistoryRepository passwordHistoryRepository, BCryptPasswordEncoder passwordEncoder) {
        this.passwordHistoryRepository = passwordHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public MessageResponse updatePassword(UpdatePasswordRequest req) {
        LocalDateTime sixMonthAgo = LocalDateTime.now().minusMonths(6);

        List<PasswordHistory> history = passwordHistoryRepository.findByUserIdAndCreatedAtAfter(
                req.getUserId(), sixMonthAgo
        );

        boolean isReused=history.stream()
                .anyMatch(
                        h-> passwordEncoder.matches(
                                req.getNewPassword(),h.getPasswordHash()
                        )
                );

        if(isReused){
            throw new PasswordReusedException(
                    "Son 6 ayda kullandığınız bir şifre giremezsiniz!"
            );
        }

        PasswordHistory newEntry = new PasswordHistory();
        newEntry.setUserId(req.getUserId());
        newEntry.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        passwordHistoryRepository.save(newEntry);
        log.info("Şifre güncellendi, userId: {}", req.getUserId());
        return new MessageResponse("Şifre başarıyla güncellendi");

    }
}
