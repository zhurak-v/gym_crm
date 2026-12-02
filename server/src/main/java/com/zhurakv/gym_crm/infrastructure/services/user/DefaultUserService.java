package com.zhurakv.gym_crm.infrastructure.services.user;

import com.zhurakv.gym_crm.core.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.core.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DefaultUserService {

    private static final Comparator<User> USER_COMPARATOR = Comparator.comparingInt(
            user -> {
                final String username = user.username();
                final String prefix = usernameBase(user.firstName(), user.lastName());

                return username.equals(prefix)
                        ? 0
                        : Integer.parseInt(username.substring(prefix.length()));
            }
    );

    private final UserRepositoryReader userRepositoryReader;
    private final UserRepositoryWriter userRepositoryWriter;

    @Autowired
    public DefaultUserService(
        final UserRepositoryReader userRepositoryReader,
        final UserRepositoryWriter userRepositoryWriter
    ) {
        this.userRepositoryReader = userRepositoryReader;
        this.userRepositoryWriter = userRepositoryWriter;
    }

    private static String usernameBase(final String firstName, final String lastName) {
        return String.format("%s.%s", firstName, lastName);
    }

    public UserResult create(final CreateUserDto dto) {
        final List<User> users = this.userRepositoryReader.findByFullName(
                dto.firstName(),
                dto.lastName(),
                Pagination.all(),
                USER_COMPARATOR
        );

        final String usernameBase = usernameBase(dto.firstName(), dto.lastName());

        final String usernameSuffix = users.isEmpty()
                ? ""
                : users.getLast().username().substring(usernameBase.length());

        final String username = usernameBase + usernameSuffix;

        return null;
    }



}
