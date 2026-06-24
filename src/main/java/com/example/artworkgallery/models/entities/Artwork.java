package com.example.artworkgallery.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "artworks")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Artwork {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "is_published", nullable = false)
    private boolean isPublished;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private Account owner;
}
