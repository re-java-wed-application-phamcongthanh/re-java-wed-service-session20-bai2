package com.example.artworkgallery.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "token_sessions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class TokenSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refresh_token_value", unique = true, nullable = false, length = 1024)
    private String refreshTokenValue;

    @Column(name = "access_token_value", nullable = true, length = 1024)
    private String accessTokenValue; // Added to enable access token revocation checks in the filter

    @Column(name = "is_revoked", nullable = false)
    private boolean isRevoked;

    @Column(name = "is_expired", nullable = false)
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;
}
