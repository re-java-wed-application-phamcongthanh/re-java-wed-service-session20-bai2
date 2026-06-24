package com.example.artworkgallery.models.repositories;

import com.example.artworkgallery.models.entities.Artwork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IArtworkRepository extends JpaRepository<Artwork, Long> {
}
