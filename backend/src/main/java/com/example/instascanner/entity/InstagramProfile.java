
package com.example.instascanner.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class InstagramProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String fullName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private Long followers;

    private Long followingCount;

    private Integer posts;

    private String category;
}
