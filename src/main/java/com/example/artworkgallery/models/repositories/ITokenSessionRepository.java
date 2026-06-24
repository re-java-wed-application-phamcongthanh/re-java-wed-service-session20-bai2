package com.example.artworkgallery.models.repositories;

import com.example.artworkgallery.models.entities.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ITokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
    Optional<TokenSession> findByAccessTokenValue(String accessTokenValue);
    List<TokenSession> findAllByAccountIdAndIsRevokedFalseAndIsExpiredFalse(Long accountId);
}
