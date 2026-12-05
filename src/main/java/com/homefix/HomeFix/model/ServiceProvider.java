package com.homefix.HomeFix.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "service_providers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String primarySkill; // e.g., PLUMBER, ELECTRICIAN, CLEANER

    private int experienceYears;

    @Column(nullable = false)
    private boolean isAvailable; // True if ready to accept jobs

    @Column(name = "verified", nullable = false)
    private boolean isVerified; // Admin approval status

    private double rating; // Average rating (e.g., 4.8)
}