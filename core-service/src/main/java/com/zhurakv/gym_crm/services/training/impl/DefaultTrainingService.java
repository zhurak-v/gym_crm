package com.zhurakv.gym_crm.services.training.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.training.AddTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.CreateTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import org.springframework.transaction.annotation.Transactional;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.training.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Service
public class DefaultTrainingService implements TrainingService {

    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final TrainingRepositoryReader trainingRepositoryReader;
    private final TrainingRepositoryWriter trainingRepositoryWriter;
    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public DefaultTrainingService(
            final TrainerRepositoryReader trainerRepositoryReader,
            final TraineeRepositoryReader traineeRepositoryReader,
            final TrainingRepositoryReader trainingRepositoryReader,
            final TrainingRepositoryWriter trainingRepositoryWriter,
            final IdentifierGenerator<Long> identifierGenerator,
            final UserRepositoryReader userRepositoryReader
    ) {
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.trainingRepositoryReader = trainingRepositoryReader;
        this.trainingRepositoryWriter = trainingRepositoryWriter;
        this.identifierGenerator = identifierGenerator;
        this.userRepositoryReader = userRepositoryReader;
    }


    @Override
    public List<TrainingResult> findByCriteria(final FindTrainingDto dto) {

        if (dto.traineeId() == null && dto.trainerId() == null) {
            return List.of();
        }

        return this.trainingRepositoryReader.findByCriteria(
                        dto.trainerId(),
                        dto.traineeId(),
                        dto.fromDate(),
                        dto.toDate(),
                        dto.specialization()
                )
                .stream()
                .map(TrainingResult::of)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingResult findById(final Long id) {
        return TrainingResult.of(this.fetchTraining(id));
    }

    @Override
    @Transactional
    public TrainingResult add(final AddTrainingDto dto) {
        final Trainer trainer = this.userRepositoryReader.findByUsername(dto.trainerUsername())
                .flatMap(user -> this.trainerRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainer " + dto.trainerUsername() + " not found"));
        final Trainee trainee = this.userRepositoryReader.findByUsername(dto.traineeUsername())
                .flatMap(user -> this.traineeRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainee " + dto.traineeUsername() + " not found"));

        final Specialization type = trainer.specializations().stream()
                .sorted()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Trainer " + dto.trainerUsername() + " has no specialization"
                ));
        final Instant startedAt = dto.date().atStartOfDay(ZoneOffset.UTC).toInstant();

        return this.create(new CreateTrainingDto(
                trainer.id(),
                trainee.id(),
                dto.name(),
                type,
                startedAt,
                startedAt.plus(Duration.ofMinutes(dto.durationMinutes()))
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingResult> findByTrainee(final FindUserTrainingsDto dto) {
        final Trainee trainee = this.userRepositoryReader.findByUsername(dto.username())
                .flatMap(user -> this.traineeRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainee " + dto.username() + " not found"));

        return this.trainingRepositoryReader
                .findByCriteria(null, trainee.id(), dto.fromDate(), dto.toDate(), dto.type())
                .stream()
                .map(TrainingResult::of)
                .filter(training -> matches(training.trainerResult().userResult(), dto.counterpartName()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingResult> findByTrainer(final FindUserTrainingsDto dto) {
        final Trainer trainer = this.userRepositoryReader.findByUsername(dto.username())
                .flatMap(user -> this.trainerRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainer " + dto.username() + " not found"));

        return this.trainingRepositoryReader
                .findByCriteria(trainer.id(), null, dto.fromDate(), dto.toDate(), dto.type())
                .stream()
                .map(TrainingResult::of)
                .filter(training -> matches(training.traineeResult().userResult(), dto.counterpartName()))
                .toList();
    }

    private static boolean matches(final UserResult user, final String name) {
        if (name == null || name.isBlank()) {
            return true;
        }
        final String needle = name.trim().toLowerCase(Locale.ROOT);
        return user.username().toLowerCase(Locale.ROOT).contains(needle)
                || (user.firstName() + " " + user.lastName()).toLowerCase(Locale.ROOT).contains(needle);
    }

    @Override
    public TrainingResult create(final CreateTrainingDto dto) {
        final Trainer trainer = fetchTrainer(dto.trainerId());
        final Trainee trainee = fetchTrainee(dto.traineeId());

        final Training training = this.trainingRepositoryWriter.save(
                new Training(
                        this.identifierGenerator.generate(),
                        trainer,
                        trainee,
                        dto.name(),
                        dto.type(),
                        dto.startedAt(),
                        dto.finishedAt()
                )
        );

        return TrainingResult.of(training);

    }

    @Override
    public TrainingResult update(final UpdateTrainingDto dto) {
        final Training training = this.fetchTraining(dto.id());

        final boolean isNameEqual = training.name().equals(dto.name());

        if (isNameEqual) {
            return TrainingResult.of(training);
        }

        if (!isNameEqual) {
            training.setName(dto.name());
        }

        final Training updatedTraining = this.trainingRepositoryWriter.update(training);

        return TrainingResult.of(updatedTraining);
    }

    @Override
    public TrainingResult delete(final DeleteDto dto) {
        if (this.trainingRepositoryReader.archived(dto.id())) {
            throw new NotFoundException("Trainee with id " + dto.id() + " already deleted");
        }

        final Training training = this.trainingRepositoryWriter.delete(dto.id());

        return TrainingResult.of(training);
    }

    private Training fetchTraining(final Long trainingId) {
        return this.trainingRepositoryReader.find(trainingId)
                .orElseThrow(() -> new NotFoundException("Training with id " + trainingId + " not found"));
    }

    private Trainer fetchTrainer(final Long trainerId) {
        return this.trainerRepositoryReader.find(trainerId)
                .orElseThrow(() -> new NotFoundException("Trainer with id " + trainerId + " not found"));
    }

    private Trainee fetchTrainee(final Long traineeId) {
        return this.traineeRepositoryReader.find(traineeId)
                .orElseThrow(() -> new NotFoundException("Trainee with id " + traineeId + " not found"));
    }


}
