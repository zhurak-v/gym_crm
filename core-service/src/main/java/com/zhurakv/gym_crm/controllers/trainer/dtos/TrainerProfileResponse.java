package com.zhurakv.gym_crm.controllers.trainer.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.controllers.common.dtos.TraineeSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainingTypeResponse;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;

import java.util.List;
import java.util.Set;

public record TrainerProfileResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("specialization") TrainingTypeResponse specialization,
        @JsonProperty("specializations") List<TrainingTypeResponse> specializations,
        @JsonProperty("audiences") Set<Audience> audiences,
        @JsonProperty("isActive") boolean isActive,
        @JsonProperty("trainees") List<TraineeSummaryResponse> trainees
) {

    public static TrainerProfileResponse of(final TrainerResult trainer, final List<TraineeResult> trainees) {
        final Specialization specialization = TrainerSummaryResponse.specializationOf(trainer);
        return new TrainerProfileResponse(
                trainer.entityResult().id(),
                trainer.userResult().username(),
                trainer.userResult().firstName(),
                trainer.userResult().lastName(),
                specialization == null ? null : TrainingTypeResponse.of(specialization),
                TrainerSummaryResponse.specializationsOf(trainer),
                trainer.audiences(),
                trainer.userResult().status() == User.UserStatus.ACTIVE,
                trainees.stream().map(TraineeSummaryResponse::of).toList()
        );
    }

}
