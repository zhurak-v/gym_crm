package com.zhurakv.gym_crm.infrastructure.services.trainer;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.trainer.*;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.core.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.core.services.trainer.TrainerService;
import com.zhurakv.gym_crm.core.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultTrainerService implements TrainerService {

    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserService userService;
    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TrainerRepositoryWriter trainerRepositoryWriter;

    @Autowired
    public DefaultTrainerService(
            final IdentifierGenerator<Long> identifierGenerator,
            final UserService userService,
            final TrainerRepositoryReader trainerRepositoryReader,
            final TrainerRepositoryWriter trainerRepositoryWriter
    ) {
        this.identifierGenerator = identifierGenerator;
        this.userService = userService;
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.trainerRepositoryWriter = trainerRepositoryWriter;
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
        final User user = this.userService.create(dto.createUserDto());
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

    private Trainer fetchTrainer(final Long id) {
        return this.trainerRepositoryReader.find(id)
                .orElseThrow(() -> new NotFoundException("Trainer with id " + id + " not found"));
    }


}
