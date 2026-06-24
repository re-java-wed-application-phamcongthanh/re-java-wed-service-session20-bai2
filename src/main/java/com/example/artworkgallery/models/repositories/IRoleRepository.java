package com.example.artworkgallery.models.repositories;

import com.example.artworkgallery.models.constants.RoleName;
import com.example.artworkgallery.models.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleName(RoleName roleName);
}
