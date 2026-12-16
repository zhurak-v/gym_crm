package com.zhurakv.gym_crm.models.entities.user;

import com.zhurakv.gym_crm.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_first_name_last_name", columnList = "first_name, last_name"),
                @Index(name = "idx_users_username", columnList = "username")
        }
)
public class User extends AbstractEntity<Long> {

    public enum UserStatus {
        ACTIVE,
        SUSPENDED,
        BANNED
    }

    public enum Role {
        TRAINEE,
        TRAINER,
        ADMIN
    }

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Set<Role> roles;

    public User(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final String firstName,
            final String lastName,
            final String username,
            final String password,
            final UserStatus status,
            final Set<Role> roles
    ) {
        super(id, createdAt, updatedAt, state);
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.status = status;
        this.roles = Set.copyOf(roles);
    }

    public User(
            final Long id,
            final String firstName,
            final String lastName,
            final String username,
            final String password,
            final Set<Role> roles
    ) {
        super(id);
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.status = UserStatus.ACTIVE;
        this.roles = Set.copyOf(roles);
    }

    protected User() {
        super();
    }

    public String firstName() {
        return this.firstName;
    }

    public String setFirstName(final String firstName) {
        this.firstName = firstName;
        return this.firstName;
    }

    public String lastName() {
        return this.lastName;
    }

    public String setLastName(final String lastName) {
        this.lastName = lastName;
        return this.lastName;
    }

    public String username() {
        return this.username;
    }

    public String password() {
        return this.password;
    }

    public String setPassword(final String password) {
        this.password = password;
        return this.password;
    }

    public UserStatus status() {
        return this.status;
    }

    public boolean active() {
        return this.status == UserStatus.ACTIVE;
    }

    public UserStatus setStatus(final UserStatus status) {
        this.status = status;
        return this.status;
    }

    public Set<Role> roles() {
        return Collections.unmodifiableSet(this.roles);
    }

    public boolean hasRole(final Role role) {
        return this.roles.contains(role);
    }

}
