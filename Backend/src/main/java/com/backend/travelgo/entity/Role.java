package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.AccountRole;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="role_id")
    Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false)
    AccountRole name;

    @OneToMany(mappedBy = "role")
    @JsonManagedReference
    Set<Account> accounts;
}
