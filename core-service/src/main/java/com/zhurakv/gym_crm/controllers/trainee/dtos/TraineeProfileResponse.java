package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.user.User;

import java.time.LocalDate;
import java.util.List;

public record TraineeProfileResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("dateOfBirth") LocalDate dateOfBirth,
        @JsonProperty("address") String address,
        @JsonProperty("isActive") boolean isActive,
        @JsonProperty("trainers") List<TrainerSummaryResponse> trainers
) {

    public static TraineeProfileResponse of(final TraineeResult trainee, final List<TrainerResult> trainers) {
        return new TraineeProfileResponse(
                trainee.entityResult().id(),
                trainee.userResult().username(),
                trainee.userResult().firstName(),
                trainee.userResult().lastName(),
                trainee.userResult().dateOfBirth(),
                trainee.userResult().address(),
                trainee.userResult().status() == User.UserStatus.ACTIVE,
                trainers.stream().map(TrainerSummaryResponse::of).toList()
        );
    }

}
