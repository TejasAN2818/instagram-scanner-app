
package com.example.instascanner.service;

import com.example.instascanner.entity.InstagramProfile;
import com.example.instascanner.repository.InstagramProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfileService {

    private final InstagramProfileRepository repository;

    public ProfileService(InstagramProfileRepository repository) {
        this.repository = repository;
    }

    public InstagramProfile save(InstagramProfile profile) {
        return repository.save(profile);
    }

    public List<InstagramProfile> getAll() {
        return repository.findAll();
    }
}
