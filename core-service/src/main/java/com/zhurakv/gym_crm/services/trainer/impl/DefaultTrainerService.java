package com.zhurakv.gym_crm.services.trainer.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainer.*;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.trainer.AttachTrainerDto;
import com.zhurakv.gym_crm.models.dtos.user.AddRoleDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeStatusDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UpdateUserDto;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import org.springframework.transaction.annotation.Transactional;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DefaultTrainerService implements TrainerService {

    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserService userService;
    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TrainerRepositoryWriter trainerRepositoryWriter;
    private final UserRepositoryReader userRepositoryReader;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final TrainingRepositoryReader trainingRepositoryReader;

    @Autowired
    public DefaultTrainerService(
            final IdentifierGenerator<Long> identifierGenerator,
            final UserService userService,
            final TrainerRepositoryReader trainerRepositoryReader,
            final TrainerRepositoryWriter trainerRepositoryWriter,
            final UserRepositoryReader userRepositoryReader,
            final TraineeRepositoryReader traineeRepositoryReader,
            final TrainingRepositoryReader trainingRepositoryReader
    ) {
        this.identifierGenerator = identifierGenerator;
        this.userService = userService;
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.trainerRepositoryWriter = trainerRepositoryWriter;
        this.userRepositoryReader = userRepositoryReader;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.trainingRepositoryReader = trainingRepositoryReader;
    }

    @Override
    public List<TrainerResult> findBySpecializationsAndAudiences(final FindTrainersDto dto) {
        return this.trainerRepositoryReader.findBySpecializationsAndAudiences(
                    dto.specializations(),
                    dto.audiences()
                )
                .stream()
                .map(TrainerResult::of)
                .toList();
    }

    @Override
    public List<TrainerResult> findFreeTrainers(final FindFreeTrainersDto dto) {
        return this.trainerRepositoryReader.findFreeTrainers(
                    dto.type(),
                    dto.audience(),
                    dto.startedAt(),
                    dto.finishedAt()
                )
                .stream()
                .map(TrainerResult::of)
                .toList();
    }

    @Override
    public TrainerResult create(final CreateTrainerDto dto) {
        final User user = this.userService.create(dto.createUserDto().withRole(User.Role.TRAINER));
        final Trainer trainer = this.trainerRepositoryWriter.save(
                new Trainer(
                        this.identifierGenerator.generate(),
                        user,
                        dto.specializations(),
                        dto.audiences()
                )
        );
        return TrainerResult.of(trainer);
    }

    @Override
    @Transactional
    public TrainerResult attachToUser(final AttachTrainerDto dto) {
        final User user = this.userRepositoryReader.find(dto.userId())
                .orElseThrow(() -> new NotFoundException("User with id " + dto.userId() + " not found"));
        if (this.trainerRepositoryReader.findByUserId(user.id()).isPresent()) {
            throw new ConflictException("User already has a trainer profile");
        }

        this.userService.addRole(new AddRoleDto(user.id(), User.Role.TRAINER));
        return TrainerResult.of(this.trainerRepositoryWriter.save(
                new Trainer(this.identifierGenerator.generate(), user, dto.specializations(), dto.audiences())
        ));
    }

    @Override
    public TrainerResult update(final UpdateTrainerDto dto) {
        final Trainer trainer = this.fetchTrainer(dto.id());

        final boolean isSpecializationsEqual = trainer.specializations().equals(dto.specializations());
        final boolean isAudiencesEqual = trainer.audiences().equals(dto.audiences());

        if (isSpecializationsEqual && isAudiencesEqual) {
            return TrainerResult.of(trainer);
        }

        if (!isAudiencesEqual) {
            trainer.setAudiences(dto.audiences());
        }

        if (!isSpecializationsEqual) {
            trainer.setSpecializations(dto.specializations());
        }

        final Trainer updatedTrainer = this.trainerRepositoryWriter.update(trainer);

        return TrainerResult.of(updatedTrainer);
    }

    @Override
    public TrainerResult delete(final DeleteDto dto) {
        if (this.trainerRepositoryReader.archived(dto.id())) {
            throw new NotFoundException("Trainer with id " + dto.id() + " already deleted");
        }

        final Trainer trainer = this.trainerRepositoryWriter.delete(dto.id());

        return TrainerResult.of(trainer);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerResult findByUsername(final FindUsersDto dto) {
        return TrainerResult.of(this.fetchByUsername(dto.username()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerResult> findByUsernames(final Set<String> usernames) {
        return usernames.stream()
                .map(this::fetchByUsername)
                .map(TrainerResult::of)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerResult> findByTraineeUsername(final FindUsersDto dto) {
        return this.trainedWith(this.fetchTraineeByUsername(dto.username())).keySet().stream()
                .map(TrainerResult::of)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TraineeTrainersResult findTraineeTrainers(final FindUsersDto dto) {
        final Map<Trainer, List<Training>> trainedWith = this.trainedWith(this.fetchTraineeByUsername(dto.username()));

        final List<TrainerTrainingsResult> trained = trainedWith.entrySet().stream()
                .map(entry -> new TrainerTrainingsResult(
                        TrainerResult.of(entry.getKey()),
                        entry.getValue().stream().map(TrainingResult::of).toList()
                ))
                .toList();

        final Set<Long> trainedIds = trainedWith.keySet().stream().map(Trainer::id).collect(Collectors.toSet());
        final List<TrainerResult> notTrained = this.trainerRepositoryReader.findAll(Pagination.all()).stream()
                .filter(Trainer::active)
                .filter(trainer -> !trainedIds.contains(trainer.id()))
                .map(TrainerResult::of)
                .toList();

        return new TraineeTrainersResult(trained, notTrained);
    }

    @Override
    @Transactional
    public TrainerResult updateProfile(final UpdateTrainerProfileDto dto) {
        final Trainer trainer = this.fetchByUsername(dto.username());
        final Long userId = trainer.user().id();

        this.userService.update(new UpdateUserDto(
                userId,
                dto.firstName(),
                dto.lastName(),
                trainer.user().dateOfBirth().orElse(null),
                trainer.user().address().orElse(null)
        ));

        if (trainer.active() != dto.active()) {
            this.userService.changeStatus(new ChangeStatusDto(userId, statusOf(dto.active())));
        }

        return TrainerResult.of(this.fetchByUsername(dto.username()));
    }

    @Override
    @Transactional
    public TrainerResult changeStatus(final ChangeActivityDto dto) {
        final Trainer trainer = this.fetchByUsername(dto.username());

        this.userService.changeStatus(new ChangeStatusDto(trainer.user().id(), statusOf(dto.active())));

        return TrainerResult.of(this.fetchByUsername(dto.username()));
    }

    private Map<Trainer, List<Training>> trainedWith(final Trainee trainee) {
        final Map<Trainer, List<Training>> result = new LinkedHashMap<>();
        for (final Training training : this.trainingRepositoryReader.findByTrainee(trainee.id())) {
            result.computeIfAbsent(training.trainer(), key -> new java.util.ArrayList<>()).add(training);
        }
        return result;
    }

    private Trainee fetchTraineeByUsername(final String username) {
        return this.userRepositoryReader.findByUsername(username)
                .flatMap(user -> this.traineeRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainee " + username + " not found"));
    }

    private Trainer fetchByUsername(final String username) {
        return this.userRepositoryReader.findByUsername(username)
                .flatMap(user -> this.trainerRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainer " + username + " not found"));
    }

    private static User.UserStatus statusOf(final boolean active) {
        return active ? User.UserStatus.ACTIVE : User.UserStatus.SUSPENDED;
    }

    private Trainer fetchTrainer(final Long id) {
        return this.trainerRepositoryReader.find(id)
                .orElseThrow(() -> new NotFoundException("Trainer with id " + id + " not found"));
    }


}
