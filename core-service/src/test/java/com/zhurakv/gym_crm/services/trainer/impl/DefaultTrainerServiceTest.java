package com.zhurakv.gym_crm.services.trainer.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainer.CreateTrainerDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerDto;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.models.dtos.trainer.FindFreeTrainersDto;
import com.zhurakv.gym_crm.services.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultTrainerServiceTest {

    private static final Set<Specialization> YOGA = Set.of(Specialization.YOGA);
    private static final Set<Audience> WOMEN = Set.of(Audience.WOMEN);

    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @Mock
    private UserService userService;
    @Mock
    private com.zhurakv.gym_crm.repositories.user.UserRepositoryReader userRepositoryReader;
    @Mock
    private TrainerRepositoryReader reader;
    @Mock
    private TrainerRepositoryWriter writer;
    @InjectMocks
    private DefaultTrainerService service;

    @Test
    void findBySpecializationsAndAudiencesReturnsMappedTrainers() {
        // Arrange
        final Trainer first = trainer(1L, YOGA, WOMEN);
        final Trainer second = trainer(2L, YOGA, WOMEN);
        when(this.reader.findBySpecializationsAndAudiences(YOGA, WOMEN)).thenReturn(List.of(first, second));

        // Act
        final List<TrainerResult> results = this.service.findBySpecializationsAndAudiences(
                new FindTrainersDto(YOGA, WOMEN));

        // Assert
        assertEquals(List.of(TrainerResult.of(first), TrainerResult.of(second)), results);
    }

    @Test
    void findBySpecializationsAndAudiencesReturnsEmptyListWhenNoTrainerMatches() {
        // Arrange
        when(this.reader.findBySpecializationsAndAudiences(Set.of(), Set.of())).thenReturn(List.of());

        // Act
        final List<TrainerResult> results = this.service.findBySpecializationsAndAudiences(
                new FindTrainersDto(Set.of(), Set.of()));

        // Assert
        assertTrue(results.isEmpty());
    }

    @Test
    void createCreatesUserAndSavesTrainerWithGeneratedIdAndGivenAttributes() {
        // Arrange
        final CreateUserDto createUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        final User user = new User(
                1L, "John", "Smith", "John.Smith", "secret", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        when(this.userService.create(createUserDto)).thenReturn(user);
        when(this.identifierGenerator.generate()).thenReturn(7L);
        when(this.writer.save(any(Trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final TrainerResult result = this.service.create(new CreateTrainerDto(createUserDto, YOGA, WOMEN));

        // Assert
        final ArgumentCaptor<Trainer> saved = ArgumentCaptor.forClass(Trainer.class);
        verify(this.writer).save(saved.capture());
        assertEquals(7L, saved.getValue().id());
        assertSame(user, saved.getValue().user());
        assertEquals(YOGA, saved.getValue().specializations());
        assertEquals(WOMEN, saved.getValue().audiences());
        assertEquals(7L, result.entityResult().id());
        assertEquals(YOGA, result.specializations());
        assertEquals(WOMEN, result.audiences());
    }

    @Test
    void createEnsuresTrainerRoleWhenMissingFromCreateUserDto() {
        // Arrange
        final CreateUserDto inputUserDto = new CreateUserDto("John", "Smith", "secret", Set.of(), LocalDate.of(1990, 1, 1), "Address");
        final CreateUserDto expectedUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        final User user = new User(
                1L, "John", "Smith", "John.Smith", "secret", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        when(this.userService.create(expectedUserDto)).thenReturn(user);
        when(this.identifierGenerator.generate()).thenReturn(7L);
        when(this.writer.save(any(Trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final TrainerResult result = this.service.create(new CreateTrainerDto(inputUserDto, YOGA, WOMEN));

        // Assert
        verify(this.userService).create(expectedUserDto);
        assertEquals(Set.of(User.Role.TRAINER), result.userResult().roles());
    }

    @Test
    void createDoesNotSaveTrainerWhenUserCreationFails() {
        // Arrange
        final CreateUserDto createUserDto = new CreateUserDto(
                "John", "Smith", "secret", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        when(this.userService.create(createUserDto)).thenThrow(new IllegalStateException("boom"));

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> this.service.create(new CreateTrainerDto(createUserDto, YOGA, WOMEN))
        );
        verifyNoInteractions(this.writer);
    }

    @Test
    void updateChangesSpecializationsAndAudiencesAndPersistsTrainer() {
        // Arrange
        final Trainer trainer = trainer(1L, YOGA, WOMEN);
        final Set<Specialization> newSpecializations = Set.of(Specialization.BOXING, Specialization.PILATES);
        final Set<Audience> newAudiences = Set.of(Audience.MEN);
        when(this.reader.find(1L)).thenReturn(Optional.of(trainer));
        when(this.writer.update(trainer)).thenReturn(trainer);

        // Act
        final TrainerResult result = this.service.update(new UpdateTrainerDto(1L, newSpecializations, newAudiences));

        // Assert
        assertEquals(newSpecializations, result.specializations());
        assertEquals(newAudiences, result.audiences());
        verify(this.writer).update(trainer);
    }

    @Test
    void updateChangesOnlySpecializationsWhenAudiencesAreSame() {
        // Arrange
        final Trainer trainer = trainer(1L, YOGA, WOMEN);
        when(this.reader.find(1L)).thenReturn(Optional.of(trainer));
        when(this.writer.update(trainer)).thenReturn(trainer);

        // Act
        final TrainerResult result = this.service.update(
                new UpdateTrainerDto(1L, Set.of(Specialization.BOXING), WOMEN));

        // Assert
        assertEquals(Set.of(Specialization.BOXING), result.specializations());
        assertEquals(WOMEN, result.audiences());
    }

    @Test
    void updateChangesOnlyAudiencesWhenSpecializationsAreSame() {
        // Arrange
        final Trainer trainer = trainer(1L, YOGA, WOMEN);
        when(this.reader.find(1L)).thenReturn(Optional.of(trainer));
        when(this.writer.update(trainer)).thenReturn(trainer);

        // Act
        final TrainerResult result = this.service.update(new UpdateTrainerDto(1L, YOGA, Set.of(Audience.MEN)));

        // Assert
        assertEquals(YOGA, result.specializations());
        assertEquals(Set.of(Audience.MEN), result.audiences());
    }

    @Test
    void updateSkipsPersistenceWhenNothingChanged() {
        // Arrange
        final Trainer trainer = trainer(1L, YOGA, WOMEN);
        when(this.reader.find(1L)).thenReturn(Optional.of(trainer));

        // Act
        final TrainerResult result = this.service.update(new UpdateTrainerDto(1L, Set.of(Specialization.YOGA),
                Set.of(Audience.WOMEN)));

        // Assert
        assertEquals(TrainerResult.of(trainer), result);
        verifyNoInteractions(this.writer);
    }

    @Test
    void updateThrowsNotFoundWhenTrainerDoesNotExist() {
        // Arrange
        when(this.reader.find(1L)).thenReturn(Optional.empty());

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.update(new UpdateTrainerDto(1L, YOGA, WOMEN))
        );

        // Assert
        assertEquals("Trainer with id 1 not found", exception.getMessage());
        verify(this.writer, never()).update(any());
    }

    @Test
    void deleteReturnsDeletedTrainerWhenNotArchived() {
        // Arrange
        final Trainer trainer = trainer(1L, YOGA, WOMEN);
        when(this.reader.archived(1L)).thenReturn(false);
        when(this.writer.delete(1L)).thenReturn(trainer);

        // Act
        final TrainerResult result = this.service.delete(new DeleteDto(1L));

        // Assert
        assertEquals(TrainerResult.of(trainer), result);
    }

    @Test
    void deleteThrowsNotFoundWhenTrainerIsAlreadyArchived() {
        // Arrange
        when(this.reader.archived(1L)).thenReturn(true);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.delete(new DeleteDto(1L))
        );

        // Assert
        assertEquals("Trainer with id 1 already deleted", exception.getMessage());
        verifyNoInteractions(this.writer);
    }

    @Test
    void findFreeTrainersReturnsMappedTrainers() {
        // Arrange
        final Instant startedAt = Instant.parse("2026-12-09T10:00:00Z");
        final Instant finishedAt = Instant.parse("2026-12-09T11:00:00Z");

        final Trainer first = trainer(1L, YOGA, WOMEN);
        final Trainer second = trainer(2L, YOGA, WOMEN);

        when(this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, startedAt, finishedAt
        )).thenReturn(List.of(first, second));

        // Act
        final List<TrainerResult> results = this.service.findFreeTrainers(
                new FindFreeTrainersDto(Specialization.YOGA, Audience.WOMEN, startedAt, finishedAt)
        );

        // Assert
        assertEquals(List.of(TrainerResult.of(first), TrainerResult.of(second)), results);
    }

    @Test
    void findFreeTrainersReturnsEmptyListWhenNoTrainerIsAvailable() {
        // Arrange
        final Instant startedAt = Instant.parse("2026-12-09T10:00:00Z");
        final Instant finishedAt = Instant.parse("2026-12-09T11:00:00Z");

        when(this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, startedAt, finishedAt
        )).thenReturn(List.of());

        // Act
        final List<TrainerResult> results = this.service.findFreeTrainers(
                new FindFreeTrainersDto(Specialization.YOGA, Audience.WOMEN, startedAt, finishedAt)
        );

        // Assert
        assertTrue(results.isEmpty());
    }

    private static Trainer trainer(final long id, final Set<Specialization> specializations,
                                   final Set<Audience> audiences) {
        return new Trainer(
                id,
                new User(id, "First" + id, "Last" + id, "First" + id + ".Last" + id, "p", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address"),
                specializations,
                audiences
        );
    }

    @Test
    void attachToUserGrantsRoleAndCreatesProfileForExistingUser() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.find(1L)).thenReturn(java.util.Optional.of(user));
        when(this.reader.findByUserId(1L)).thenReturn(java.util.Optional.empty());
        when(this.identifierGenerator.generate()).thenReturn(5L);
        when(this.writer.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final var result = this.service.attachToUser(new com.zhurakv.gym_crm.models.dtos.trainer.AttachTrainerDto(1L, Set.of(com.zhurakv.gym_crm.models.entities.trainer.Specialization.values()[0]), Set.of()));

        // Assert
        assertEquals(5L, result.entityResult().id());
        verify(this.userService).addRole(new com.zhurakv.gym_crm.models.dtos.user.AddRoleDto(1L, User.Role.TRAINER));
    }

    @Test
    void attachToUserThrowsConflictWhenProfileAlreadyExists() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "p", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.find(1L)).thenReturn(java.util.Optional.of(user));
        when(this.reader.findByUserId(1L)).thenReturn(java.util.Optional.of(new Trainer(5L, user, Set.of(com.zhurakv.gym_crm.models.entities.trainer.Specialization.values()[0]), Set.of())));

        // Act & Assert
        assertThrows(
                com.zhurakv.gym_crm.models.exceptions.ConflictException.class,
                () -> this.service.attachToUser(new com.zhurakv.gym_crm.models.dtos.trainer.AttachTrainerDto(1L, Set.of(com.zhurakv.gym_crm.models.entities.trainer.Specialization.values()[0]), Set.of()))
        );
        verifyNoInteractions(this.writer);
    }

}
