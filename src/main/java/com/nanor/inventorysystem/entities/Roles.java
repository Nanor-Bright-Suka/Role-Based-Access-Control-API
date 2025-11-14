package com.nanor.inventorysystem.entities;


import com.nanor.inventorysystem.enums.RoleEnum;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "roles")
public class Roles {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private RoleEnum name;

    @Column(nullable = false)
    private String description;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;


    @ManyToMany(mappedBy = "roles")
    private Set<UserEntity> users = new HashSet<>();


    public Roles() {}

    public Long getId() { return id; }
    public RoleEnum getName() { return name; }
    public void setName(RoleEnum name){this.name = name;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description = description;}
    public Date getCreatedAt(){return createdAt;}
    public void setCreatedAt(Date createdAt){this.createdAt = createdAt;}
    public Date getUpdatedAt(){return  updatedAt;}
    public void setUpdatedAt(Date updatedAt){this.updatedAt = updatedAt;}
    public  Set<UserEntity> getUsers(){return  users;}
    public void  setUsers(Set<UserEntity> users){this.users = users;}
}
