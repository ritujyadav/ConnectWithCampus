package com.campusconnect.web.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full display name (e.g. "Ravi Kumar") */
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String username;   // kept for Spring Security login

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false)
    private String email;

    /**
     * College-issued UUID — entered by the student during registration.
     * Must be unique; no two accounts can share the same college UUID.
     */
    @Column(unique = true, nullable = false, updatable = false)
    private String uuid;

    /**
     * Role: ROLE_STUDENT or ROLE_ADMIN
     * Stored as "ROLE_STUDENT" / "ROLE_ADMIN" so Spring Security
     * hasRole("STUDENT") / hasRole("ADMIN") works out of the box.
     */
    @Column(nullable = false)
    private String role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Issue> issues;
}