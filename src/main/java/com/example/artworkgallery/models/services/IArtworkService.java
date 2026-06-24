package com.example.artworkgallery.models.services;

import com.example.artworkgallery.models.dtos.res.ArtworkDTO;

import java.util.List;

public interface IArtworkService {
    List<ArtworkDTO> getAllArtworks();
}
