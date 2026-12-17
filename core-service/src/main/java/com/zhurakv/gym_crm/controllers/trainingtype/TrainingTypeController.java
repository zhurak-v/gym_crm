package com.zhurakv.gym_crm.controllers.trainingtype;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.common.TrainingTypeResponse;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/training-types")
@Tag(name = "Training types", description = "Constant list of training types")
public class TrainingTypeController {

    @GetMapping
    @Operation(summary = "Get training types")
    @Authorize
    public ResponseEntity<List<TrainingTypeResponse>> findAll() {
        return ResponseEntity.ok(Arrays.stream(Specialization.values())
                .map(TrainingTypeResponse::of).toList());
    }

}
