package com.zhurakv.gym_crm.facades;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.zhurakv.gym_crm.controllers.dto.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.dto.TraineeSummaryResponse;
import com.zhurakv.gym_crm.controllers.dto.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.dto.TrainerProfileResponse;
import com.zhurakv.gym_crm.controllers.dto.UpdateTrainerCompetenciesRequest;
import com.zhurakv.gym_crm.controllers.dto.UpdateTrainerRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.FindFreeTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.training.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainerFacade {

    private final TrainerService trainerService;
    private final TraineeService traineeService;
    private final TrainingService trainingService;

    @Autowired
    public TrainerFacade(
            final TrainerService trainerService,
            final TraineeService traineeService,
            final TrainingService trainingService
    ) {
        this.trainerService = trainerService;
        this.traineeService = traineeService;
        this.trainingService = trainingService;
    }

    public List<TrainerSummaryResponse> search(final Set<Specialization> specializations) {
        final FindTrainersDto criteria = new FindTrainersDto(
                specializations == null ? Set.of() : specializations
        );
        return this.trainerService.findBySpecializations(criteria).stream()
                .map(TrainerSummaryResponse::of)
                .toList();
    }

    public List<TrainerSummaryResponse> findFree(
            final Specialization type,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        return this.trainerService.findFreeTrainers(
                        new FindFreeTrainersDto(type, startedAt, finishedAt)
                ).stream()
                .map(TrainerSummaryResponse::of)
                .toList();
    }

    public TrainerProfileResponse get(final String username) {
        return this.profile(this.trainerService.findByUsername(new FindUsersDto(username)));
    }

    public List<TraineeSummaryResponse> trainees(final String username) {
        return this.traineeService.findByTrainerUsername(new FindUsersDto(username)).stream()
                .map(TraineeSummaryResponse::of)
                .toList();
    }

    public List<TrainingResponse> trainings(
            final String username,
            final LocalDate periodFrom,
            final LocalDate periodTo,
            final String traineeName
    ) {
        return this.trainingService.findByTrainer(
                        new FindUserTrainingsDto(username, periodFrom, periodTo, traineeName, null)
                ).stream()
                .map(TrainingResponse::ofTrainer)
                .toList();
    }

    public TrainerProfileResponse updateProfile(final UpdateTrainerRequest request) {
        return this.profile(this.trainerService.updateProfile(request.toDto()));
    }

    public TrainerProfileResponse updateCompetencies(final Long id, final UpdateTrainerCompetenciesRequest request) {
        return this.profile(this.trainerService.update(request.toDto(id)));
    }

    public void changeActivity(final ChangeActivityRequest request) {
        this.trainerService.changeStatus(request.toDto());
    }

    public void delete(final Long id) {
        this.trainerService.delete(new DeleteDto(id));
    }

    private TrainerProfileResponse profile(final TrainerResult trainer) {
        return TrainerProfileResponse.of(
                trainer,
                this.traineeService.findByTrainerUsername(new FindUsersDto(trainer.userResult().username()))
        );
    }

}
