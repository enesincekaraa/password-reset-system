package com.enesincekara.user.repository;

import com.enesincekara.user.entity.PasswordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory, Long> {

    @Query("select p from PasswordHistory p " +
            "where p.userId = :userId " +
            "and p.createdAt > :after")
    List<PasswordHistory> findByUserIdAndCreatedAtAfter(
            @Param("userId") Long userId,
            @Param("after") LocalDateTime after);
}
