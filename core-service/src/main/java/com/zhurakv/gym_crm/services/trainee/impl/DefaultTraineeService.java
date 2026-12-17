package com.zhurakv.gym_crm.services.trainee.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainee.UpdateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.AttachTraineeDto;
import com.zhurakv.gym_crm.models.dtos.user.AddRoleDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeStatusDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UpdateUserDto;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import org.springframework.transaction.annotation.Transactional;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DefaultTraineeService implements TraineeService {

    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserService userService;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final TraineeRepositoryWriter traineeRepositoryWriter;
    private final UserRepositoryReader userRepositoryReader;
    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TrainingRepositoryReader trainingRepositoryReader;
    private final TrainingRepositoryWriter trainingRepositoryWriter;

    @Autowired
    public DefaultTraineeService(
            final IdentifierGenerator<Long> identifierGenerator,
            final UserService userService,
            final TraineeRepositoryReader traineeRepositoryReader,
            final TraineeRepositoryWriter traineeRepositoryWriter,
            final UserRepositoryReader userRepositoryReader,
            final TrainerRepositoryReader trainerRepositoryReader,
            final TrainingRepositoryReader trainingRepositoryReader,
            final TrainingRepositoryWriter trainingRepositoryWriter
    ) {
        this.identifierGenerator = identifierGenerator;
        this.userService = userService;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.traineeRepositoryWriter = traineeRepositoryWriter;
        this.userRepositoryReader = userRepositoryReader;
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.trainingRepositoryReader = trainingRepositoryReader;
        this.trainingRepositoryWriter = trainingRepositoryWriter;
    }

    @Override
    public TraineeResult create(final CreateTraineeDto dto) {
        final User user = this.userService.create(dto.createUserDto().withRole(User.Role.TRAINEE));
        final Trainee trainee = this.traineeRepositoryWriter.save(
                new Trainee(
                        this.identifierGenerator.generate(),
                        user
                )
        );
        return TraineeResult.of(trainee);
    }

    @Override
    @Transactional
    public TraineeResult attachToUser(final AttachTraineeDto dto) {
        final User user = this.userRepositoryReader.find(dto.userId())
                .orElseThrow(() -> new NotFoundException("User with id " + dto.userId() + " not found"));
        if (this.traineeRepositoryReader.findByUserId(user.id()).isPresent()) {
            throw new ConflictException("User already has a trainee profile");
        }

        this.userService.addRole(new AddRoleDto(user.id(), User.Role.TRAINEE));
        return TraineeResult.of(this.traineeRepositoryWriter.save(
                new Trainee(this.identifierGenerator.generate(), user)
        ));
    }

    @Override
    public TraineeResult delete(final DeleteDto dto) {
        if (this.traineeRepositoryReader.archived(dto.id())) {
            throw new NotFoundException("Trainee with id " + dto.id() + " already deleted");
        }

        final Trainee trainee = this.traineeRepositoryWriter.delete(dto.id());

        return TraineeResult.of(trainee);
    }

    @Override
    @Transactional(readOnly = true)
    public TraineeResult findByUsername(final FindUsersDto dto) {
        return TraineeResult.of(this.fetchByUsername(dto.username()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TraineeResult> findByTrainerUsername(final FindUsersDto dto) {
        final Trainer trainer = this.userRepositoryReader.findByUsername(dto.username())
                .flatMap(user -> this.trainerRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainer " + dto.username() + " not found"));

        final Map<Long, Trainee> trainees = this.trainingRepositoryReader.findByTrainer(trainer.id())
                .stream()
                .map(Training::trainee)
                .collect(Collectors.toMap(Trainee::id, Function.identity(), (first, second) -> first));

        return trainees.values().stream().map(TraineeResult::of).toList();
    }

    @Override
    @Transactional
    public TraineeResult update(final UpdateTraineeDto dto) {
        final Trainee trainee = this.fetchByUsername(dto.username());
        final Long userId = trainee.user().id();

        this.userService.update(new UpdateUserDto(
                userId,
                dto.firstName(),
                dto.lastName(),
                dto.dateOfBirth(),
                dto.address()
        ));

        if (trainee.active() != dto.active()) {
            this.userService.changeStatus(new ChangeStatusDto(userId, statusOf(dto.active())));
        }

        return TraineeResult.of(this.fetchByUsername(dto.username()));
    }

    @Override
    @Transactional
    public TraineeResult changeStatus(final ChangeActivityDto dto) {
        final Trainee trainee = this.fetchByUsername(dto.username());

        this.userService.changeStatus(new ChangeStatusDto(trainee.user().id(), statusOf(dto.active())));

        return TraineeResult.of(this.fetchByUsername(dto.username()));
    }

    @Override
    @Transactional
    public TraineeResult deleteByUsername(final FindUsersDto dto) {
        final Trainee trainee = this.fetchByUsername(dto.username());
        final TraineeResult result = TraineeResult.of(trainee);

        this.trainingRepositoryReader.findByTrainee(trainee.id())
                .forEach(training -> this.trainingRepositoryWriter.delete(training.id()));
        this.traineeRepositoryWriter.delete(trainee.id());
        this.userService.delete(new DeleteDto(trainee.user().id()));

        return result;
    }

    private Trainee fetchByUsername(final String username) {
        return this.userRepositoryReader.findByUsername(username)
                .flatMap(user -> this.traineeRepositoryReader.findByUserId(user.id()))
                .orElseThrow(() -> new NotFoundException("Trainee " + username + " not found"));
    }

    private static User.UserStatus statusOf(final boolean active) {
        return active ? User.UserStatus.ACTIVE : User.UserStatus.SUSPENDED;
    }
}
