package com.nanor.inventorysystem.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshTokens {
    @Id
    @UuidGenerator
    private UUID id;

    private Instant expiresAt;
    private String token;
    private boolean available = true;
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private UserEntity user;

    public RefreshTokens(){};

    public UUID getId() {return id;}
    public String getToken() {return token;}
    public void setToken(String token) {this.token = token;}
    public UserEntity getUser() {return user;}
    public void setUser(UserEntity user) {this.user = user;}
    public Instant getExpiresAt() {return expiresAt;}
    public void setExpiresAt(Instant expiresAt) {this.expiresAt = expiresAt;}
    public Boolean getAvailable() {return available;}
    public void setAvailable(Boolean available) {this.available = available;}
    public Instant getCreatedAt() {return createdAt;}
    public void setCreatedAt(Instant createdAt) {this.createdAt = createdAt;}

}
