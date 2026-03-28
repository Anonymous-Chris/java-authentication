package com.chris.jwtauthentication.models;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
//springboot provides interface "UserDetails" with props and methods
//need to override methods
//need to implements the interface
@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Integer id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, length = 100,nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @CreationTimestamp
    @Column(updatable = false, nullable = false, name="created_at")
    private Date createdAt;

    @CreationTimestamp
    @Column(updatable = true, nullable = false, name="updated_at")
    private Date updatedAt;


}
