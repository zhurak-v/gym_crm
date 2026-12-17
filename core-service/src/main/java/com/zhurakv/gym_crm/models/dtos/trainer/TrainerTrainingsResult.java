package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import java.util.List;

public record TrainerTrainingsResult(
        @JsonProperty("trainer")
        @NotNull TrainerResult trainer,
        @JsonProperty("trainings")
        @NotNull List<TrainingResult> trainings
) {}
