package com.zhurakv.gym_crm.controllers.trainer.dtos;

import com.zhurakv.gym_crm.controllers.common.TraineeSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.TrainingTypeResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;

import java.util.List;

public record TrainerProfileResponse(
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("specialization") TrainingTypeResponse specialization,
        @JsonProperty("isActive") boolean isActive,
        @JsonProperty("trainees") List<TraineeSummaryResponse> trainees
) {

    public static TrainerProfileResponse of(final TrainerResult trainer, final List<TraineeResult> trainees) {
        final Specialization specialization = TrainerSummaryResponse.specializationOf(trainer);
        return new TrainerProfileResponse(
                trainer.userResult().username(),
                trainer.userResult().firstName(),
                trainer.userResult().lastName(),
                specialization == null ? null : TrainingTypeResponse.of(specialization),
                trainer.userResult().status() == User.UserStatus.ACTIVE,
                trainees.stream().map(TraineeSummaryResponse::of).toList()
        );
    }

}
