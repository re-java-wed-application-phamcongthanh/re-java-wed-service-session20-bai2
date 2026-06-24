package com.example.artworkgallery.models.services;

import com.example.artworkgallery.models.dtos.req.LoginReq;
import com.example.artworkgallery.models.dtos.req.TokenRefreshRequest;
import com.example.artworkgallery.models.dtos.res.JwtRes;
import com.example.artworkgallery.models.dtos.res.TokenRefreshResponse;

public interface IAuthService {
    JwtRes login(LoginReq loginReq);
    TokenRefreshResponse refreshToken(TokenRefreshRequest refreshReq);
    void logout();
}
