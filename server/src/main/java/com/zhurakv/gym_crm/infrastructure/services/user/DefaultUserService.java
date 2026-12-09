package com.zhurakv.gym_crm.infrastructure.services.user;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.core.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.core.models.dtos.user.UpdateUserDto;
import com.zhurakv.gym_crm.core.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.core.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.core.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DefaultUserService implements UserService {

    private static final Comparator<User> USER_COMPARATOR = Comparator.comparingLong(
            DefaultUserService::extractUsernameSuffix
    );

    private final UserRepositoryReader userRepositoryReader;
    private final UserRepositoryWriter userRepositoryWriter;
    private final IdentifierGenerator<Long> identifierGenerator;

    @Autowired
    public DefaultUserService(
            final UserRepositoryReader userRepositoryReader,
            final UserRepositoryWriter userRepositoryWriter,
            final IdentifierGenerator<Long> identifierGenerator
    ) {
        this.userRepositoryReader = userRepositoryReader;
        this.userRepositoryWriter = userRepositoryWriter;
        this.identifierGenerator = identifierGenerator;
    }

    @Override
    public Optional<UserResult> findByUsername(final FindUsersDto dto) {
        return this.userRepositoryReader.findByUsername(dto.username())
                .map(UserResult::of);
    }

    @Override
    public User create(final CreateUserDto dto) {
        final List<User> existingUsers = this.findExistingUsers(dto);

        final String username = this.generateUsername(dto, existingUsers);

       final User user = new User(
               this.identifierGenerator.generate(),
               dto.firstName(),
               dto.lastName(),
               username,
               dto.password()
       );

       return this.userRepositoryWriter.save(user);
    }

    @Override
    public UserResult delete(final DeleteDto dto) {
        if (this.userRepositoryReader.archived(dto.id())) {
            throw new NotFoundException("User with id " + dto.id() + " already deleted");
        }

        final User user = this.userRepositoryWriter.delete(dto.id());

        return UserResult.of(user);
    }

    @Override
    public UserResult update(final UpdateUserDto dto) {
        final User user = this.fetchUser(dto.id());

        final boolean isFirstNameEqual = user.firstName().equals(dto.firstName());
        final boolean isLastNameEqual = user.lastName().equals(dto.lastName());

        if (isFirstNameEqual && isLastNameEqual) {
            return UserResult.of(user);
        }

        if (!isFirstNameEqual) {
            user.setFirstName(dto.firstName());
        }

        if (!isLastNameEqual) {
            user.setLastName(dto.lastName());
        }

        final User updatedUser = this.userRepositoryWriter.update(user);

        return UserResult.of(updatedUser);
    }

    private User fetchUser(final Long id) {
        return this.userRepositoryReader.find(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    private List<User> findExistingUsers(final CreateUserDto dto) {
        return this.userRepositoryReader.findByFullName(
                dto.firstName(),
                dto.lastName(),
                Pagination.all(),
                USER_COMPARATOR
        );
    }

    private String generateUsername(final CreateUserDto dto, final List<User> existingUsers) {
        final String usernameBase = usernameBase(dto.firstName(), dto.lastName());

        if (existingUsers.isEmpty()) {
            return usernameBase;
        }

        final long nextSuffix = extractUsernameSuffix(existingUsers.getLast()) + 1;

        return usernameBase + nextSuffix;
    }

    private static long extractUsernameSuffix(
            final User user
    ) {
        final String prefix = usernameBase(user.firstName(), user.lastName());

        if (user.username().equals(prefix)) {
            return 0;
        }

        return Long.parseLong(user.username().substring(prefix.length()));
    }

    private static String usernameBase(final String firstName, final String lastName) {
        return String.format("%s.%s", firstName, lastName);
    }
}
