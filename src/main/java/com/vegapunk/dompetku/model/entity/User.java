package com.vegapunk.dompetku.model.entity;

import com.vegapunk.dompetku.model.enums.Role;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    private String avatarUrl;

    @OneToMany(mappedBy = "users", cascade = CascadeType.ALL)
    private List<Account> accounts;

    @OneToMany(mappedBy = "users", cascade = CascadeType.ALL)
    private List<Category> categories;

    @OneToMany(mappedBy = "users", cascade = CascadeType.ALL)
    private List<Debt> debts;

    @OneToMany(mappedBy = "users", cascade = CascadeType.ALL)
    private List<Budget> budgets;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private LocalCredentials localCredentials;

    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = false;

    private LocalDateTime accountLockedUntil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SocialConnection> socialConnections = new HashSet<>();
}
