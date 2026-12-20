package com.zhurakv.gym_crm.services.training.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.training.CreateTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultTrainingServiceTest {

    private static final Instant START = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant END = Instant.parse("2025-01-01T11:00:00Z");

    @Mock
    private TrainerRepositoryReader trainerReader;
    @Mock
    private TraineeRepositoryReader traineeReader;
    @Mock
    private TrainingRepositoryReader trainingReader;
    @Mock
    private TrainingRepositoryWriter trainingWriter;
    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @InjectMocks
    private DefaultTrainingService service;

    private final Trainer trainer = new Trainer(
            1L, new User(1L, "Tom", "Trainer", "Tom.Trainer", "p", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address"),
            Set.of(Specialization.YOGA), Set.of(Audience.WOMEN));
    private final Trainee trainee = new Trainee(
            2L, new User(2L, "Tim", "Trainee", "Tim.Trainee", "p", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

    @Test
    void findReturnsEmptyListWithoutQueryingRepositoryWhenNoFilterIsGiven() {
        // Act
        final List<TrainingResult> results = this.service.findByCriteria(new FindTrainingDto(
                null, null, null, null, null));

        // Assert
        assertTrue(results.isEmpty());
        verifyNoInteractions(this.trainingReader);
    }

    @Test
    void findByTrainerAndTraineeQueriesByBothIdsWhenBothAreGiven() {
        // Arrange
        final Training training = this.training(5L, "Yoga");
        when(this.trainingReader.findByCriteria(
                1L,
                2L,
                null,
                null,
                null
        )).thenReturn(List.of(training));

        // Act
        final List<TrainingResult> results = this.service.findByCriteria(new FindTrainingDto(1L, 2L, null, null, null));

        // Assert
        assertEquals(List.of(TrainingResult.of(training)), results);
        verifyNoMoreInteractions(this.trainingReader);
    }

    @Test
    void findQueriesByTrainerOnlyWhenTraineeIdIsMissing() {
        final Training training = training(5L, "Yoga");

        when(trainingReader.findByCriteria(1L, null, null, null, null))
                .thenReturn(List.of(training));

        final List<TrainingResult> results = service.findByCriteria(
                new FindTrainingDto(1L, null, null, null, null)
        );

        assertEquals(List.of(TrainingResult.of(training)), results);
        verifyNoMoreInteractions(trainingReader);
    }

    @Test
    void findQueriesByTraineeOnlyWhenTrainerIdIsMissing() {
        final Training training = training(5L, "Yoga");

        when(trainingReader.findByCriteria(null, 2L, null, null, null))
                .thenReturn(List.of(training));

        final List<TrainingResult> results = service.findByCriteria(
                new FindTrainingDto(null, 2L, null, null, null)
        );

        assertEquals(List.of(TrainingResult.of(training)), results);
        verifyNoMoreInteractions(trainingReader);
    }

    @Test
    void findReturnsEmptyListWhenRepositoryFindsNothing() {
        // Arrange
        when(this.trainingReader.findByCriteria(
                1L,
                2L,
                null,
                null,
                null
        )).thenReturn(List.of());

        // Act
        final List<TrainingResult> results = this.service.findByCriteria(new FindTrainingDto(1L, 2L, null, null, null));

        // Assert
        assertTrue(results.isEmpty());
    }

    @Test
    void findByIdReturnsMappedTrainingWhenExists() {
        // Arrange
        final Training training = this.training(5L, "Yoga");
        when(this.trainingReader.find(5L)).thenReturn(Optional.of(training));

        // Act
        final TrainingResult result = this.service.findById(5L);

        // Assert
        assertEquals(TrainingResult.of(training), result);
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        // Arrange
        when(this.trainingReader.find(5L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> this.service.findById(5L));
    }

    @Test
    void createSavesTrainingWithGeneratedIdAndResolvedParticipants() {
        // Arrange
        when(this.trainerReader.find(1L)).thenReturn(Optional.of(this.trainer));
        when(this.traineeReader.find(2L)).thenReturn(Optional.of(this.trainee));
        when(this.identifierGenerator.generate()).thenReturn(9L);
        when(this.trainingWriter.save(any(Training.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final TrainingResult result = this.service.create(
                new CreateTrainingDto(1L, 2L, "Morning yoga", Specialization.YOGA, START, END));

        // Assert
        final ArgumentCaptor<Training> saved = ArgumentCaptor.forClass(Training.class);
        verify(this.trainingWriter).save(saved.capture());
        assertEquals(9L, saved.getValue().id());
        assertSame(this.trainer, saved.getValue().trainer());
        assertSame(this.trainee, saved.getValue().trainee());
        assertEquals("Morning yoga", saved.getValue().name());
        assertEquals(Specialization.YOGA, saved.getValue().type());
        assertEquals(START, saved.getValue().startedAt());
        assertEquals(END, saved.getValue().finishedAt());
        assertEquals(9L, result.entityResult().id());
    }

    @Test
    void createThrowsNotFoundWhenTrainerDoesNotExist() {
        // Arrange
        when(this.trainerReader.find(1L)).thenReturn(Optional.empty());

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.create(new CreateTrainingDto(1L, 2L, "Yoga", Specialization.YOGA, START, END))
        );

        // Assert
        assertEquals("Trainer with id 1 not found", exception.getMessage());
        verifyNoInteractions(this.trainingWriter);
    }

    @Test
    void createThrowsNotFoundWhenTraineeDoesNotExist() {
        // Arrange
        when(this.trainerReader.find(1L)).thenReturn(Optional.of(this.trainer));
        when(this.traineeReader.find(2L)).thenReturn(Optional.empty());

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.create(new CreateTrainingDto(1L, 2L, "Yoga", Specialization.YOGA, START, END))
        );

        // Assert
        assertEquals("Trainee with id 2 not found", exception.getMessage());
        verifyNoInteractions(this.trainingWriter);
    }

    @Test
    void updateRenamesTrainingAndPersistsIt() {
        // Arrange
        final Training training = this.training(5L, "Old name");
        when(this.trainingReader.find(5L)).thenReturn(Optional.of(training));
        when(this.trainingWriter.update(training)).thenReturn(training);

        // Act
        final TrainingResult result = this.service.update(new UpdateTrainingDto(5L, "New name"));

        // Assert
        assertEquals("New name", result.name());
        verify(this.trainingWriter).update(training);
    }

    @Test
    void updateSkipsPersistenceWhenNameIsUnchanged() {
        // Arrange
        final Training training = this.training(5L, "Same name");
        when(this.trainingReader.find(5L)).thenReturn(Optional.of(training));

        // Act
        final TrainingResult result = this.service.update(new UpdateTrainingDto(5L, "Same name"));

        // Assert
        assertEquals(TrainingResult.of(training), result);
        verifyNoInteractions(this.trainingWriter);
    }

    @Test
    void updateThrowsNotFoundWhenTrainingDoesNotExist() {
        // Arrange
        when(this.trainingReader.find(5L)).thenReturn(Optional.empty());

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.update(new UpdateTrainingDto(5L, "New name"))
        );

        // Assert
        assertEquals("Training with id 5 not found", exception.getMessage());
        verifyNoInteractions(this.trainingWriter);
    }

    @Test
    void deleteReturnsDeletedTrainingWhenNotArchived() {
        // Arrange
        final Training training = this.training(5L, "Yoga");
        when(this.trainingReader.archived(5L)).thenReturn(false);
        when(this.trainingWriter.delete(5L)).thenReturn(training);

        // Act
        final TrainingResult result = this.service.delete(new DeleteDto(5L));

        // Assert
        assertEquals(TrainingResult.of(training), result);
    }

    @Test
    void deleteThrowsNotFoundWhenTrainingIsAlreadyArchived() {
        // Arrange
        when(this.trainingReader.archived(5L)).thenReturn(true);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.service.delete(new DeleteDto(5L))
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        verifyNoInteractions(this.trainingWriter);
    }

    private Training training(final long id, final String name) {
        return new Training(id, this.trainer, this.trainee, name, Specialization.YOGA, START, END);
    }

}
