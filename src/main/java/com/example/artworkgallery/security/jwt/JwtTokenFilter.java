package com.example.artworkgallery.security.jwt;

import com.example.artworkgallery.models.entities.TokenSession;
import com.example.artworkgallery.models.repositories.ITokenSessionRepository;
import com.example.artworkgallery.security.principal.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {

    private final MyUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final ITokenSessionRepository tokenSessionRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = getTokenFromRequest(request);
            if (token != null) {
                String username = jwtUtils.extractUsername(token);
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // Validate JWT properties (signature, expiration)
                    if (jwtUtils.validateToken(token, userDetails)) {
                        // Check DB session: session must exist and not be revoked/expired
                        Optional<TokenSession> dbSessionOpt = tokenSessionRepository.findByAccessTokenValue(token);
                        if (dbSessionOpt.isPresent()) {
                            TokenSession dbSession = dbSessionOpt.get();
                            if (!dbSession.isRevoked() && !dbSession.isExpired()) {
                                Authentication authentication = new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());
                                SecurityContextHolder.getContext().setAuthentication(authentication);
                            } else {
                                log.warn("Token Session is revoked or expired in the database");
                            }
                        } else {
                            log.warn("Token Session is not found in the database");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Authentication check failed: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
