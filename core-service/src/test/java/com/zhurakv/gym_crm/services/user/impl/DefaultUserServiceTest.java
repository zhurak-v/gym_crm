package com.zhurakv.gym_crm.services.user.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UpdateUserDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultUserServiceTest {

    @Mock
    private UserRepositoryReader reader;
    @Mock
    private UserRepositoryWriter writer;
    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @InjectMocks
    private DefaultUserService service;

    @Test
    void findByUsernameReturnsMappedUserWhenUserExists() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        // Act
        final Optional<UserResult> result = this.service.findByUsername(new FindUsersDto("John.Smith"));

        // Assert
        assertEquals(UserResult.of(user), result.orElseThrow());
    }

    @Test
    void findByUsernameReturnsEmptyWhenUserDoesNotExist() {
        // Arrange
        when(this.reader.findByUsername("unknown")).thenReturn(Optional.empty());

        // Act
        final Optional<UserResult> result = this.service.findByUsername(new FindUsersDto("unknown"));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createUsesBaseUsernameWhenNoUserWithSameFullNameExists() {
        // Arrange
        this.stubSaveAndIdentifier(10L);
        this.stubExistingUsers("John", "Smith", List.of());

        // Act
        final User created = this.service.create(new CreateUserDto("John", "Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals(10L, created.id());
        assertEquals("John.Smith", created.username());
        assertEquals("John", created.firstName());
        assertEquals("Smith", created.lastName());
        assertEquals("secret", created.password());
        assertEquals(User.UserStatus.ACTIVE, created.status());
        assertEquals(Set.of(User.Role.TRAINEE), created.roles());
        verify(this.writer).save(created);
    }

    @Test
    void createAppendsSuffixOneWhenOnlyBaseUsernameIsTaken() {
        // Arrange
        this.stubSaveAndIdentifier(10L);
        this.stubExistingUsers("John", "Smith", List.of(
                new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address")
        ));

        // Act
        final User created = this.service.create(new CreateUserDto("John", "Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals("John.Smith1", created.username());
    }

    @Test
    void createIncrementsSuffixOfLastExistingUser() {
        // Arrange
        this.stubSaveAndIdentifier(10L);
        this.stubExistingUsers("John", "Smith", List.of(
                new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"),
                new User(2L, "John", "Smith", "John.Smith1", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"),
                new User(3L, "John", "Smith", "John.Smith7", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address")
        ));

        // Act
        final User created = this.service.create(new CreateUserDto("John", "Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals("John.Smith8", created.username());
    }

    @Test
    void createSearchesExistingUsersByFullNameWithoutPaginationLimit() {
        // Arrange
        this.stubSaveAndIdentifier(10L);
        this.stubExistingUsers("John", "Smith", List.of());
        final ArgumentCaptor<Pagination> pagination = ArgumentCaptor.forClass(Pagination.class);

        // Act
        this.service.create(new CreateUserDto("John", "Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        verify(this.reader).findByFullName(any(), any(), pagination.capture(), any());
        assertEquals(0L, pagination.getValue().offset());
        assertEquals(Integer.MAX_VALUE, pagination.getValue().length());
    }

    @Test
    void createOrdersExistingUsersByUsernameSuffixNumerically() {
        // Arrange
        this.stubSaveAndIdentifier(10L);
        this.stubExistingUsers("John", "Smith", List.of());
        final ArgumentCaptor<Comparator<User>> sorter = ArgumentCaptor.forClass(Comparator.class);
        final User base = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User ninth = new User(2L, "John", "Smith", "John.Smith9", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User tenth = new User(3L, "John", "Smith", "John.Smith10", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");

        // Act
        this.service.create(new CreateUserDto("John", "Smith", "secret", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        verify(this.reader).findByFullName(any(), any(), any(), sorter.capture());
        final List<User> sorted = List.of(tenth, base, ninth).stream().sorted(sorter.getValue()).toList();
        assertEquals(List.of(base, ninth, tenth), sorted);
    }

    @Test
    void deleteReturnsDeletedUserWhenUserIsNotArchived() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.archived(1L)).thenReturn(false);
        when(this.writer.delete(1L)).thenReturn(user);

        // Act
        final UserResult result = this.service.delete(new DeleteDto(1L));

        // Assert
        assertEquals(UserResult.of(user), result);
    }

    @Test
    void deleteThrowsNotFoundWhenUserIsAlreadyArchived() {
        // Arrange
        when(this.reader.archived(1L)).thenReturn(true);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.delete(new DeleteDto(1L))
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals("User with id 1 already deleted", exception.getMessage());
        verifyNoInteractions(this.writer);
    }

    @Test
    void deletePropagatesNotFoundWhenRepositoryDoesNotKnowUser() {
        // Arrange
        when(this.reader.archived(1L)).thenThrow(new NotFoundException("missing"));

        // Act & Assert
        assertThrows(NotFoundException.class, () -> this.service.delete(new DeleteDto(1L)));
        verifyNoInteractions(this.writer);
    }

    @Test
    void updateChangesFirstAndLastNameAndPersistsUser() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));
        when(this.writer.update(user)).thenReturn(user);

        // Act
        final UserResult result = this.service.update(new UpdateUserDto(1L, "Jane", "Doe", LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals("Jane", result.firstName());
        assertEquals("Doe", result.lastName());
        assertEquals("John.Smith", result.username());
        verify(this.writer).update(user);
    }

    @Test
    void updateChangesOnlyFirstNameWhenLastNameIsSame() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));
        when(this.writer.update(user)).thenReturn(user);

        // Act
        final UserResult result = this.service.update(new UpdateUserDto(1L, "Jane", "Smith", LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals("Jane", result.firstName());
        assertEquals("Smith", result.lastName());
    }

    @Test
    void updateChangesOnlyLastNameWhenFirstNameIsSame() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));
        when(this.writer.update(user)).thenReturn(user);

        // Act
        final UserResult result = this.service.update(new UpdateUserDto(1L, "John", "Doe", LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals("John", result.firstName());
        assertEquals("Doe", result.lastName());
    }

    @Test
    void updateSkipsPersistenceWhenNamesAreUnchanged() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));

        // Act
        final UserResult result = this.service.update(new UpdateUserDto(1L, "John", "Smith", LocalDate.of(1990, 1, 1), "Address"));

        // Assert
        assertEquals(UserResult.of(user), result);
        verifyNoInteractions(this.writer);
    }

    @Test
    void updateThrowsNotFoundWhenUserDoesNotExist() {
        // Arrange
        when(this.reader.find(1L)).thenReturn(Optional.empty());

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.update(new UpdateUserDto(1L, "Jane", "Doe", LocalDate.of(1990, 1, 1), "Address"))
        );

        // Assert
        assertEquals("User with id 1 not found", exception.getMessage());
        verify(this.writer, never()).update(any());
    }

    private void stubSaveAndIdentifier(final long id) {
        when(this.identifierGenerator.generate()).thenReturn(id);
        when(this.writer.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void stubExistingUsers(final String firstName, final String lastName, final List<User> users) {
        when(this.reader.findByFullName(eq(firstName), eq(lastName), any(), any()))
                .thenReturn(users);
    }

    @Test
    void addRoleGrantsRoleAndPersistsUser() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));
        when(this.writer.update(user)).thenReturn(user);

        // Act
        final UserResult result = this.service.addRole(new com.zhurakv.gym_crm.models.dtos.user.AddRoleDto(1L, User.Role.TRAINER));

        // Assert
        assertEquals(Set.of(User.Role.TRAINEE, User.Role.TRAINER), result.roles());
        verify(this.writer).update(user);
    }

    @Test
    void addRoleThrowsConflictWhenUserAlreadyHasRole() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.reader.find(1L)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                com.zhurakv.gym_crm.models.exceptions.ConflictException.class,
                () -> this.service.addRole(new com.zhurakv.gym_crm.models.dtos.user.AddRoleDto(1L, User.Role.TRAINEE))
        );
        verify(this.writer, never()).update(any());
    }

}
