package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.zhurakv.gym_crm.controllers.common.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.TraineeTrainersResult;

import java.util.List;

public record TrainerTrainedResponse(
        @JsonProperty("trained") List<Trained> trained,
        @JsonProperty("notTrained") List<TrainerSummaryResponse> notTrained
) {

    public record Trained(
            @JsonProperty("trainer") TrainerSummaryResponse trainer,
            @JsonProperty("trainings") List<TrainingResponse> trainings
    ) {}

    public static TrainerTrainedResponse of(final TraineeTrainersResult result) {
        return new TrainerTrainedResponse(
                result.trained().stream()
                        .map(item -> new Trained(
                                TrainerSummaryResponse.of(item.trainer()),
                                item.trainings().stream()
                                        .map(training -> TrainingResponse.ofTrainee(training))
                                        .toList()
                        ))
                        .toList(),
                result.notTrained().stream().map(TrainerSummaryResponse::of).toList()
        );
    }

}
