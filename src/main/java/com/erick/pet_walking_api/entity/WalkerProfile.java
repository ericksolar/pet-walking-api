package com.erick.pet_walking_api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "walkers")
@Getter
@Setter
@NoArgsConstructor
public class WalkerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 255)
    private String bio;

    @Column(nullable = false,precision = 10, scale = 0)
    private BigDecimal pricePerHour;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING) //obligatorio
    private ServiceType serviceType;

    private boolean available = true; //	por defecto true

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
