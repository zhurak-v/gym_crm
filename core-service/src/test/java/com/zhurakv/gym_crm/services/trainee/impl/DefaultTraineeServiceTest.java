package com.zhurakv.gym_crm.services.trainee.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultTraineeServiceTest {

    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @Mock
    private UserService userService;
    @Mock
    private TraineeRepositoryReader reader;
    @Mock
    private TraineeRepositoryWriter writer;
    @InjectMocks
    private DefaultTraineeService service;

    @Test
    void createCreatesUserAndSavesTraineeWithGeneratedId() {
        // Arrange
        final CreateUserDto createUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINEE));
        final User user = new User(
                1L, "John", "Smith", "John.Smith", "secret", Set.of(User.Role.TRAINEE));
        when(this.userService.create(createUserDto)).thenReturn(user);
        when(this.identifierGenerator.generate()).thenReturn(5L);
        when(this.writer.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final TraineeResult result = this.service.create(new CreateTraineeDto(createUserDto));

        // Assert
        final ArgumentCaptor<Trainee> saved = ArgumentCaptor.forClass(Trainee.class);
        verify(this.writer).save(saved.capture());
        assertEquals(5L, saved.getValue().id());
        assertSame(user, saved.getValue().user());
        assertEquals(5L, result.entityResult().id());
        assertEquals("John.Smith", result.userResult().username());
    }

    @Test
    void createEnsuresTraineeRoleWhenMissingFromCreateUserDto() {
        // Arrange
        final CreateUserDto inputUserDto = new CreateUserDto("John", "Smith", "secret", Set.of());
        final CreateUserDto expectedUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINEE));
        final User user = new User(
                1L, "John", "Smith", "John.Smith", "secret", Set.of(User.Role.TRAINEE));
        when(this.userService.create(expectedUserDto)).thenReturn(user);
        when(this.identifierGenerator.generate()).thenReturn(5L);
        when(this.writer.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final TraineeResult result = this.service.create(new CreateTraineeDto(inputUserDto));

        // Assert
        verify(this.userService).create(expectedUserDto);
        assertEquals(Set.of(User.Role.TRAINEE), result.userResult().roles());
    }

    @Test
    void createDoesNotSaveTraineeWhenUserCreationFails() {
        // Arrange
        final CreateUserDto createUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINEE));
        when(this.userService.create(createUserDto)).thenThrow(new IllegalStateException("boom"));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> this.service.create(new CreateTraineeDto(createUserDto)));
        verifyNoInteractions(this.writer);
    }

    @Test
    void deleteReturnsDeletedTraineeWhenNotArchived() {
        // Arrange
        final Trainee trainee = new Trainee(
                3L, new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE)));
        when(this.reader.archived(3L)).thenReturn(false);
        when(this.writer.delete(3L)).thenReturn(trainee);

        // Act
        final TraineeResult result = this.service.delete(new DeleteDto(3L));

        // Assert
        assertEquals(TraineeResult.of(trainee), result);
    }

    @Test
    void deleteThrowsNotFoundWhenTraineeIsAlreadyArchived() {
        // Arrange
        when(this.reader.archived(3L)).thenReturn(true);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.delete(new DeleteDto(3L))
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals("Trainee with id 3 already deleted", exception.getMessage());
        verifyNoInteractions(this.writer);
    }

    @Test
    void deletePropagatesNotFoundWhenTraineeDoesNotExist() {
        // Arrange
        when(this.reader.archived(3L)).thenThrow(new NotFoundException("missing"));

        // Act & Assert
        assertThrows(NotFoundException.class, () -> this.service.delete(new DeleteDto(3L)));
        verifyNoInteractions(this.writer);
    }

}
