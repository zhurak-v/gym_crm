package com.zhurakv.gym_crm.facades;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.zhurakv.gym_crm.controllers.dto.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.dto.TraineeProfileResponse;
import com.zhurakv.gym_crm.controllers.dto.TrainerTrainedResponse;
import com.zhurakv.gym_crm.controllers.dto.UpdateTraineeRequest;
import com.zhurakv.gym_crm.controllers.dto.UpdateTraineeTrainersRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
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
public class TraineeFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TraineeFacade(
            final TraineeService traineeService,
            final TrainerService trainerService,
            final TrainingService trainingService
    ) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public TraineeProfileResponse get(final String username) {
        return this.profile(this.traineeService.findByUsername(new FindUsersDto(username)));
    }

    public TrainerTrainedResponse trainers(final String username) {
        return TrainerTrainedResponse.of(
                this.trainerService.findTraineeTrainers(new FindUsersDto(username))
        );
    }

    public List<TrainerSummaryResponse> availableTrainers(final String username) {
        return this.trainerService.findTraineeTrainers(new FindUsersDto(username)).notTrained().stream()
                .map(TrainerSummaryResponse::of)
                .toList();
    }

    public List<TrainingResponse> trainings(
            final String username,
            final LocalDate periodFrom,
            final LocalDate periodTo,
            final String trainerName,
            final Specialization trainingType
    ) {
        return this.trainingService.findByTrainee(
                        new FindUserTrainingsDto(username, periodFrom, periodTo, trainerName, trainingType)
                ).stream()
                .map(TrainingResponse::ofTrainee)
                .toList();
    }

    public TraineeProfileResponse update(final UpdateTraineeRequest request) {
        return this.profile(this.traineeService.update(request.toDto()));
    }

    public List<TrainerSummaryResponse> updateTrainers(final UpdateTraineeTrainersRequest request) {
        this.traineeService.findByUsername(new FindUsersDto(request.traineeUsername()));
        final Set<String> usernames = request.trainers().stream()
                .map(UpdateTraineeTrainersRequest.TrainerUsername::username)
                .collect(Collectors.toSet());
        return this.trainerService.findByUsernames(usernames).stream()
                .map(TrainerSummaryResponse::of)
                .toList();
    }

    public void changeActivity(final ChangeActivityRequest request) {
        this.traineeService.changeStatus(request.toDto());
    }

    public void deleteByUsername(final String username) {
        this.traineeService.deleteByUsername(new FindUsersDto(username));
    }

    public void delete(final Long id) {
        this.traineeService.delete(new DeleteDto(id));
    }

    private TraineeProfileResponse profile(final TraineeResult trainee) {
        final List<TrainerResult> trainers = this.trainerService.findByTraineeUsername(
                new FindUsersDto(trainee.userResult().username())
        );
        return TraineeProfileResponse.of(trainee, trainers);
    }

}
