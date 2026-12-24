package com.zhurakv.gym_crm.facades;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.zhurakv.gym_crm.controllers.dto.TrainingTypeResponse;
import com.zhurakv.gym_crm.controllers.dto.CreateTrainingRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainingResponse;
import com.zhurakv.gym_crm.controllers.dto.UpdateTrainingRequest;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.services.training.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainingFacade {

    private final TrainingService trainingService;

    @Autowired
    public TrainingFacade(final TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    public TrainingResponse create(final CreateTrainingRequest request) {
        return TrainingResponse.of(this.trainingService.add(request.toDto()));
    }

    public List<TrainingResponse> search(
            final Long trainerId,
            final Long traineeId,
            final LocalDate fromDate,
            final LocalDate toDate,
            final Specialization trainingType
    ) {
        return this.trainingService.findByCriteria(
                        new FindTrainingDto(trainerId, traineeId, fromDate, toDate, trainingType)
                ).stream()
                .map(TrainingResponse::of)
                .toList();
    }

    public List<TrainingTypeResponse> types() {
        return Arrays.stream(Specialization.values())
                .map(TrainingTypeResponse::of)
                .toList();
    }

    public TrainingResponse get(final Long id) {
        return TrainingResponse.of(this.trainingService.findById(id));
    }

    public TrainingResponse update(final Long id, final UpdateTrainingRequest request) {
        return TrainingResponse.of(this.trainingService.update(request.toDto(id)));
    }

    public void delete(final Long id) {
        this.trainingService.delete(new DeleteDto(id));
    }

}
