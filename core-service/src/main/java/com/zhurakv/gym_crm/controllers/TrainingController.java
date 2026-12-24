package com.zhurakv.gym_crm.controllers;

import java.time.LocalDate;
import java.util.List;

import com.zhurakv.gym_crm.controllers.common.ValidationSupport;
import com.zhurakv.gym_crm.controllers.dto.TrainingTypeResponse;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.dto.CreateTrainingRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainingResponse;
import com.zhurakv.gym_crm.controllers.dto.UpdateTrainingRequest;
import com.zhurakv.gym_crm.facades.TrainingFacade;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/trainings")
@Tag(name = "Trainings", description = "Training management, search and training types")
public class TrainingController {

    private final TrainingFacade trainingFacade;

    @Autowired
    public TrainingController(final TrainingFacade trainingFacade) {
        this.trainingFacade = trainingFacade;
    }

    @PostMapping
    @Authorize
    @Operation(
            summary = "Create training",
            description = "Schedules a training using trainer and trainee usernames, date and duration.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Training created"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
            }
    )
    public ResponseEntity<TrainingResponse> create(@Valid @RequestBody final CreateTrainingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.trainingFacade.create(request));
    }

    @GetMapping
    @Authorize
    @Operation(
            summary = "Search trainings by criteria",
            description = "Filters by trainerId, traineeId, date range and trainingType. "
                    + "Returns an empty list when both trainerId and traineeId are omitted.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainings list"),
                    @ApiResponse(responseCode = "400", description = "Invalid date range")
            }
    )
    public ResponseEntity<List<TrainingResponse>> search(
            @RequestParam(value = "trainerId", required = false) final Long trainerId,
            @RequestParam(value = "traineeId", required = false) final Long traineeId,
            @RequestParam(value = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate fromDate,
            @RequestParam(value = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate toDate,
            @RequestParam(value = "trainingType", required = false) final Specialization trainingType
    ) {
        ValidationSupport.requireValidDateRange(fromDate, toDate, "fromDate", "toDate");
        return ResponseEntity.ok(this.trainingFacade.search(trainerId, traineeId, fromDate, toDate, trainingType));
    }

    @GetMapping("/types")
    @Authorize
    @Operation(
            summary = "Get training types",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Training types returned")
            }
    )
    public ResponseEntity<List<TrainingTypeResponse>> types() {
        return ResponseEntity.ok(this.trainingFacade.types());
    }

    @GetMapping("/{id}")
    @Authorize
    @Operation(
            summary = "Get training by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Training found"),
                    @ApiResponse(responseCode = "404", description = "Training not found")
            }
    )
    public ResponseEntity<TrainingResponse> get(@PathVariable("id") final Long id) {
        return ResponseEntity.ok(this.trainingFacade.get(id));
    }

    @PutMapping("/{id}")
    @Authorize
    @Operation(
            summary = "Update training",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Training updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Training not found")
            }
    )
    public ResponseEntity<TrainingResponse> update(
            @PathVariable("id") final Long id,
            @Valid @RequestBody final UpdateTrainingRequest request
    ) {
        return ResponseEntity.ok(this.trainingFacade.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Authorize
    @Operation(
            summary = "Delete training by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Training deleted"),
                    @ApiResponse(responseCode = "404", description = "Training not found")
            }
    )
    public ResponseEntity<Void> delete(@PathVariable("id") final Long id) {
        this.trainingFacade.delete(id);
        return ResponseEntity.ok().build();
    }

}
