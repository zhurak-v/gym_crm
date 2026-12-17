package com.zhurakv.gym_crm.controllers.training;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.training.dtos.AddTrainingRequest;
import com.zhurakv.gym_crm.services.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/trainings")
@Tag(name = "Trainings", description = "Training management")
public class TrainingController {

    private final TrainingService trainingService;

    @Autowired
    public TrainingController(final TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping
    @Operation(
            summary = "Add training",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Training added"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
            }
    )
    @Authorize
    public ResponseEntity<Void> add(@Valid @RequestBody final AddTrainingRequest request) {
        this.trainingService.add(request.toDto());
        return ResponseEntity.ok().build();
    }

}
