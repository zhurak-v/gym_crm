package com.zhurakv.gym_crm.infrastructure.services.training;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.training.CreateTrainingDto;
import com.zhurakv.gym_crm.core.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.core.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.core.models.dtos.training.UpdateTrainingDto;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.core.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.core.services.training.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

@Service
public class DefaultTrainingService implements TrainingService {

    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final TrainingRepositoryReader trainingRepositoryReader;
    private final TrainingRepositoryWriter trainingRepositoryWriter;
    private final IdentifierGenerator<Long> identifierGenerator;

    @Autowired
    public DefaultTrainingService(
            final TrainerRepositoryReader trainerRepositoryReader,
            final TraineeRepositoryReader traineeRepositoryReader,
            final TrainingRepositoryReader trainingRepositoryReader,
            final TrainingRepositoryWriter trainingRepositoryWriter,
            final IdentifierGenerator<Long> identifierGenerator
    ) {
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.trainingRepositoryReader = trainingRepositoryReader;
        this.trainingRepositoryWriter = trainingRepositoryWriter;
        this.identifierGenerator = identifierGenerator;
    }


    @Override
    public List<TrainingResult> findByTrainerAndTrainee(final FindTrainingDto dto) {

        if (dto.traineeId() == null && dto.trainerId() == null) {
            return List.of();
        }

        if (dto.traineeId() != null && dto.trainerId() != null) {
            return this.trainingRepositoryReader.findByTrainerAndTrainee(dto.trainerId(), dto.traineeId())
                    .stream()
                    .map(TrainingResult::of)
                    .toList();
        }

        if (dto.trainerId() != null) {
            return this.trainingRepositoryReader.findByTrainer(dto.trainerId())
                    .stream()
                    .map(TrainingResult::of)
                    .toList();
        }

        return this.trainingRepositoryReader.findByTrainee(dto.traineeId())
                .stream()
                .map(TrainingResult::of)
                .toList();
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
