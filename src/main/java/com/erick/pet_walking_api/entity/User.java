package com.erick.pet_walking_api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(length = 20)
    private String phone;

    @Column(length = 255)
    private String address;

    // Tabla aparte USER_ROLES (user_id, role_name)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", length = 20)
    @Setter(AccessLevel.NONE) // nadie cambia los roles "a mano"
    private Set<Role> roles = new HashSet<>();

    // Composición: un usuario PUEDE tener un perfil de paseador
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    private WalkerProfile walkerProfile;

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // null = activo. Con fecha = borrado lógicamente.
    @Setter(AccessLevel.NONE) // solo se cambia con delete(), nunca con un setter suelto
    private LocalDateTime deletedAt;

    // ---- Comportamiento (encapsulamiento) ----

    public void becomeOwner() {
        roles.add(Role.OWNER);
    }

    public void becomeWalker(WalkerProfile profile) {
        profile.setUser(this); // 1. el perfil apunta al usuario
        this.walkerProfile = profile; // 2. el usuario apunta al perfil (lado inverso, mappedBy)
        roles.add(Role.WALKER); // 3. se le agrega el rol
    }

    public boolean isOwner() {
        return roles.contains(Role.OWNER);
    }

    public boolean isWalker() {
        return roles.contains(Role.WALKER);
    }

    // ADMIN no se gana con una acción: otra persona (o el arranque de la app) lo
    // otorga
    public void grantAdmin() {
        roles.add(Role.ADMIN);
    }

    public boolean isAdmin() {
        return roles.contains(Role.ADMIN);
    }

    public void delete() {
        this.deletedAt = LocalDateTime.now();
        if (walkerProfile != null) {
            walkerProfile.setAvailable(false); // deja de salir en GET /api/walkers
        }
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

}