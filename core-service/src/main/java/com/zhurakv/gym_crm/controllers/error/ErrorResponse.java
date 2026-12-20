package com.zhurakv.gym_crm.controllers.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.exceptions.ValidationException.FieldViolation;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Error details")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
        @JsonProperty("code")
        @Schema(example = "NOT_FOUND") String code,
        @JsonProperty("message")
        @Schema(example = "Trainee John.Smith not found") String message,
        @JsonProperty("violations")
        @Schema(description = "Per-field validation errors") List<FieldViolation> violations
) {

    public ErrorResponse(final String code, final String message) {
        this(code, message, List.of());
    }

}
