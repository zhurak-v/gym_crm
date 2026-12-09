package com.zhurakv.gym_crm.core.repositories.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryReader extends RepositoryReader<Long, User> {

    @NotNull
    List<User> findByFullName(
            @NotNull final String firstName,
            @NotNull final String lastName,
            @NotNull final Pagination pagination,
            @NotNull final Comparator<? super User> filter
    );

    @NotNull
    Optional<User> findByUsername(@NotNull final String username);

}