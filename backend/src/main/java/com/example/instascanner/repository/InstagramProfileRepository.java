package com.example.instascanner.repository;

import com.example.instascanner.entity.InstagramProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstagramProfileRepository
        extends JpaRepository<InstagramProfile, Long> {

    boolean existsByUsername(String username);
}