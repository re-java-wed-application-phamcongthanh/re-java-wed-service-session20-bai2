package com.example.artworkgallery.models.services.impl;

import com.example.artworkgallery.exceptions.HttpBadRequestException;
import com.example.artworkgallery.exceptions.TokenRefreshException;
import com.example.artworkgallery.models.dtos.req.LoginReq;
import com.example.artworkgallery.models.dtos.req.TokenRefreshRequest;
import com.example.artworkgallery.models.dtos.res.JwtRes;
import com.example.artworkgallery.models.dtos.res.TokenRefreshResponse;
import com.example.artworkgallery.models.entities.Account;
import com.example.artworkgallery.models.entities.TokenSession;
import com.example.artworkgallery.models.repositories.ITokenSessionRepository;
import com.example.artworkgallery.models.services.IAuthService;
import com.example.artworkgallery.security.jwt.JwtUtils;
import com.example.artworkgallery.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ITokenSessionRepository tokenSessionRepository;

    @Override
    @Transactional
    public JwtRes login(LoginReq loginReq) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginReq.getUsername(), loginReq.getPassword())
            );
        } catch (AuthenticationException e) {
            throw new HttpBadRequestException("Username or password is incorrect");
        }

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        Account account = userDetails.getAccount();

        // 1. Generate Access Token & Refresh Token
        String accessToken = jwtUtils.generateAccessToken(account.getUsername(), account.getRoles());
        String refreshToken = jwtUtils.generateRefreshToken(account.getUsername());

        // 2. Save Session to Database
        TokenSession tokenSession = TokenSession.builder()
                .refreshTokenValue(refreshToken)
                .accessTokenValue(accessToken)
                .isRevoked(false)
                .isExpired(false)
                .account(account)
                .build();

        tokenSessionRepository.save(tokenSession);

        // 3. Map roles using Java Stream API
        Set<String> roleNames = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return JwtRes.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .roles(roleNames)
                .username(account.getUsername())
                .build();
    }

    @Override
    @Transactional
    public TokenRefreshResponse refreshToken(TokenRefreshRequest refreshReq) {
        String refreshTokenStr = refreshReq.getRefreshToken();

        // Look up session in DB
        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshTokenStr)
                .orElseThrow(() -> new TokenRefreshException(refreshTokenStr, "Refresh token is not in database!"));

        // Check if session is revoked/expired
        if (session.isRevoked() || session.isExpired()) {
            throw new TokenRefreshException(refreshTokenStr, "Refresh token is revoked or expired!");
        }

        // Validate physical expiration of JWT
        if (jwtUtils.isTokenExpired(refreshTokenStr)) {
            session.setExpired(true);
            tokenSessionRepository.save(session);
            throw new TokenRefreshException(refreshTokenStr, "Refresh token is physically expired!");
        }

        Account account = session.getAccount();

        // Generate a new access token
        String newAccessToken = jwtUtils.generateAccessToken(account.getUsername(), account.getRoles());

        // Update session's access token value
        session.setAccessTokenValue(newAccessToken);
        tokenSessionRepository.save(session);

        return TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenStr)
                .build();
    }

    @Override
    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Account account = userDetails.getAccount();

            // Find all active sessions for this account
            List<TokenSession> activeSessions = tokenSessionRepository
                    .findAllByAccountIdAndIsRevokedFalseAndIsExpiredFalse(account.getId());

            // Use Java Stream API to map and update the status of each session
            List<TokenSession> revokedSessions = activeSessions.stream()
                    .map(session -> {
                        session.setRevoked(true);
                        session.setExpired(true);
                        return session;
                    })
                    .collect(Collectors.toList());

            tokenSessionRepository.saveAll(revokedSessions);

            // Clear Security Context
            SecurityContextHolder.clearContext();
        } else {
            throw new HttpBadRequestException("User is not authenticated");
        }
    }
}
