package com.example.instascanner.controller;

import com.example.instascanner.entity.InstagramProfile;
import com.example.instascanner.service.ProfileService;
import com.example.instascanner.service.ScannerService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin("*")
public class ProfileController {

    private final ProfileService service;
    private final ScannerService scannerService;

    public ProfileController(
            ProfileService service,
            ScannerService scannerService
    ) {
        this.service = service;
        this.scannerService = scannerService;
    }

    @PostMapping
    public InstagramProfile save(
            @RequestBody InstagramProfile profile
    ) {
        return service.save(profile);
    }

    @GetMapping
    public List<InstagramProfile> getAll() {
        return service.getAll();
    }

    @PostMapping("/scan")
    public String scanScreenshot(
            @RequestParam("file")
            MultipartFile file
    ) {
        return scannerService.scan(file);
    }
}