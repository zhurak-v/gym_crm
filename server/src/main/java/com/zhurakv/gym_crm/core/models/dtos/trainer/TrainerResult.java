package com.zhurakv.gym_crm.core.models.dtos.trainer;

import com.zhurakv.gym_crm.core.models.dtos.EntityResult;
import com.zhurakv.gym_crm.core.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record TrainerResult(
        @NotNull EntityResult entityResult,
        @NotNull UserResult userResult,
        @NotNull Set<Specialization> specializations,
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
