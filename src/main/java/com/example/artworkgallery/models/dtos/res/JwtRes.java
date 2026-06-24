package com.example.artworkgallery.models.dtos.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtRes {
    private String accessToken;
    @Builder.Default
    private String type = "Bearer";
    private Set<String> roles;
    private String refreshToken;
    private String username;
}
