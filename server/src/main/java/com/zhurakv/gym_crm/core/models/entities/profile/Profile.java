package com.zhurakv.gym_crm.core.models.entities.profile;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public class Profile extends AbstractEntity<Long> {

    private final User user;
    private String firstName;
    private String lastName;
    private String biography;
    private LocalDate birthDate;
    private String avatarUrl;
    private String address;

    public Profile(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final User user,
            final String firstName,
            final String lastName,
            final String biography,
            final LocalDate birthDate,
            final String avatarUrl,
            final String address
    ) {
        super(id, createdAt, updatedAt);
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.biography = biography;
        this.birthDate = birthDate;
        this.avatarUrl = avatarUrl;
        this.address = address;
    }

    public Profile(
            final Long id,
            final User user,
            final String firstName,
            final String lastName,
            final String biography,
            final LocalDate birthDate,
            final String avatarUrl,
            final String address
    ) {
        super(id);
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.biography = biography;
        this.birthDate = birthDate;
        this.avatarUrl = avatarUrl;
        this.address = address;
    }

    public User user() {
        return this.user;
    }

    public Optional<String> firstName() {
        return Optional.ofNullable(this.firstName);
    }

    public String setFirstName(final String firstName) {
        this.firstName = firstName;
        return this.firstName;
    }

    public Optional<String> lastName() {
        return Optional.ofNullable(this.lastName);
    }

    public String setLastName(final String lastName) {
        this.lastName = lastName;
        return this.lastName;
    }

    public Optional<String> biography() {
        return Optional.ofNullable(this.biography);
    }

    public String setBiography(final String biography) {
        this.biography = biography;
        return this.biography;
    }

    public Optional<LocalDate> birthDate() {
        return Optional.ofNullable(this.birthDate);
    }

    public LocalDate setBirthDate(final LocalDate birthDate) {
        this.birthDate = birthDate;
        return this.birthDate;
    }

    public Optional<String> avatarUrl() {
        return Optional.ofNullable(this.avatarUrl);
    }

    public String setAvatarUrl(final String avatarUrl) {
        this.avatarUrl = avatarUrl;
        return this.avatarUrl;
    }

    public Optional<String> address() {
        return Optional.ofNullable(this.address);
    }

    public String setAddress(final String address) {
        this.address = address;
        return this.address;
    }

}
