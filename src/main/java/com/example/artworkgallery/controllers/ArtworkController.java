package com.example.artworkgallery.controllers;

import com.example.artworkgallery.models.dtos.wrapper.DataRes;
import com.example.artworkgallery.models.services.IArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gallery")
@RequiredArgsConstructor
public class ArtworkController {

    private final IArtworkService artworkService;

    @GetMapping("/artworks")
    public ResponseEntity<DataRes> getArtworks() {
        return ResponseEntity.ok(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(artworkService.getAllArtworks())
                        .build()
        );
    }
}
