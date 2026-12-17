package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record TrainerResult(
        @JsonProperty("entityResult")
        @NotNull EntityResult entityResult,
        @JsonProperty("userResult")
        @NotNull UserResult userResult,
        @JsonProperty("specializations")
        @NotNull Set<Specialization> specializations,
        @JsonProperty("audiences")
        @NotNull Set<Audience> audiences
) {
    public static TrainerResult of(final Trainer trainer) {
        return new TrainerResult(
                EntityResult.of(trainer),
                UserResult.of(trainer.user()),
                trainer.specializations(),
                trainer.audiences()
        );
    }
}
