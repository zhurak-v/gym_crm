package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record TraineeTrainersResult(
        @JsonProperty("trained")
        @NotNull List<TrainerTrainingsResult> trained,
        @JsonProperty("notTrained")
        @NotNull List<TrainerResult> notTrained
) {}
