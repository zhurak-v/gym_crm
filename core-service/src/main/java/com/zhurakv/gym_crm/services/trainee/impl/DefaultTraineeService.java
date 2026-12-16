package com.zhurakv.gym_crm.services.trainee.impl;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DefaultTraineeService implements TraineeService {

    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserService userService;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final TraineeRepositoryWriter traineeRepositoryWriter;

    @Autowired
    public DefaultTraineeService(
            final IdentifierGenerator<Long> identifierGenerator,
            final UserService userService,
            final TraineeRepositoryReader traineeRepositoryReader,
            final TraineeRepositoryWriter traineeRepositoryWriter
    ) {
        this.identifierGenerator = identifierGenerator;
        this.userService = userService;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.traineeRepositoryWriter = traineeRepositoryWriter;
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
    public TraineeResult delete(final DeleteDto dto) {
        if (this.traineeRepositoryReader.archived(dto.id())) {
            throw new NotFoundException("Trainee with id " + dto.id() + " already deleted");
        }

        final Trainee trainee = this.traineeRepositoryWriter.delete(dto.id());

        return TraineeResult.of(trainee);
    }
}
