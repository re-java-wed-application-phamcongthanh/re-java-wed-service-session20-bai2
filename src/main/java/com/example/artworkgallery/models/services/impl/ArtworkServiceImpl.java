package com.example.artworkgallery.models.services.impl;

import com.example.artworkgallery.models.constants.RoleName;
import com.example.artworkgallery.models.dtos.res.ArtworkDTO;
import com.example.artworkgallery.models.entities.Account;
import com.example.artworkgallery.models.entities.Artwork;
import com.example.artworkgallery.models.repositories.IArtworkRepository;
import com.example.artworkgallery.models.services.IArtworkService;
import com.example.artworkgallery.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkServiceImpl implements IArtworkService {

    private final IArtworkRepository artworkRepository;

    @Override
    public List<ArtworkDTO> getAllArtworks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof MyUserDetails userDetails)) {
            throw new IllegalStateException("Authentication context is missing or invalid");
        }

        Account currentAccount = userDetails.getAccount();

        // Check user roles using Java Stream API (no arrays allowed)
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(RoleName.ROLE_ADMIN.name()));

        boolean isArtist = auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(RoleName.ROLE_ARTIST.name()));

        List<Artwork> allArtworks = artworkRepository.findAll();

        // Perform required Stream API filtering
        return allArtworks.stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        // Admin sees all artworks (published & unpublished)
                        return true;
                    }
                    if (isArtist) {
                        // Artist sees published artworks OR their own unpublished artworks
                        return artwork.isPublished() || 
                                (artwork.getOwner() != null && artwork.getOwner().getId().equals(currentAccount.getId()));
                    }
                    // Safe fallback: non-privileged accounts only see published artworks
                    return artwork.isPublished();
                })
                .map(artwork -> ArtworkDTO.builder()
                        .id(artwork.getId())
                        .title(artwork.getTitle())
                        .description(artwork.getDescription())
                        .isPublished(artwork.isPublished())
                        .ownerId(artwork.getOwner() != null ? artwork.getOwner().getId() : null)
                        .ownerUsername(artwork.getOwner() != null ? artwork.getOwner().getUsername() : null)
                        .build())
                .collect(Collectors.toList());
    }
}
