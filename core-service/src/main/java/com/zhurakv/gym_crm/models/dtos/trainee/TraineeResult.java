package com.zhurakv.gym_crm.models.dtos.trainee;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import jakarta.validation.constraints.NotNull;

public record TraineeResult(
        @JsonProperty("entityResult")
        @NotNull EntityResult entityResult,
        @JsonProperty("userResult")
        @NotNull UserResult userResult
) {
    public static TraineeResult of(final Trainee trainee) {
        return new TraineeResult(
                EntityResult.of(trainee),
                UserResult.of(trainee.user())
        );
    }
}
