package com.zhurakv.gym_crm.core.models.dtos.trainee;

import com.zhurakv.gym_crm.core.models.dtos.EntityResult;
import com.zhurakv.gym_crm.core.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import jakarta.validation.constraints.NotNull;

public record TraineeResult(
        @NotNull EntityResult entityResult,
        @NotNull UserResult userResult
) {
    public static TraineeResult of(final Trainee trainee) {
        return new TraineeResult(
                EntityResult.of(trainee),
                UserResult.of(trainee.user())
        );
    }
}
