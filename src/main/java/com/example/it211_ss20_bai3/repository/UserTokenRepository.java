package com.example.it211_ss20_bai3.repository;

import com.example.it211_ss20_bai3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);

    @Query("SELECT t FROM UserToken t WHERE t.user.id = :userId AND (t.expired = false OR t.revoked = false)")
    List<UserToken> findAllValidTokensByUser(Long userId);
}
