package com.zhurakv.gym_crm.controllers.common.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Short trainee description")
public record TraineeSummaryResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName
) {

    public static TraineeSummaryResponse of(final TraineeResult trainee) {
        return new TraineeSummaryResponse(
                trainee.entityResult().id(),
                trainee.userResult().username(),
                trainee.userResult().firstName(),
                trainee.userResult().lastName()
        );
    }

}
