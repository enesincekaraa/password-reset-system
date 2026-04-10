package com.enesincekara.auth.repository;

import com.enesincekara.auth.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Query("SELECT t FROM PasswordResetToken t " +
            "WHERE t.user.id = :userId " +
            "AND t.used = false " +
            "AND t.expiresAt > :now")
    List<PasswordResetToken> findActiveTokensByUserId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now );


    @Modifying
    @Transactional
    @Query("UPDATE PasswordResetToken t " +
            "SET t.used = true " +
            "WHERE t.user.id = :userId " +
            "AND t.used = false")    void invalidateAllByUserId( @Param("userId") Long userId);

    @Query("SELECT t FROM PasswordResetToken t " +
            "WHERE t.used = false " +
            "AND t.expiresAt > :now")
    List<PasswordResetToken> findAllActiveTokens(@Param("now") LocalDateTime now);
}
