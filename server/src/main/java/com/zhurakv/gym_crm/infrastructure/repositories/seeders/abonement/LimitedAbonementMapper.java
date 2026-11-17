package com.zhurakv.gym_crm.infrastructure.repositories.seeders.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.LimitedAbonement;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.membership_plan.LimitedMembershipPlanRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class LimitedAbonementMapper implements Mapper<LimitedAbonementSeed, LimitedAbonement> {

    private final AbonementSeedLoader loader;
    private final TraineeRepositoryReader traineeRepositoryReader;
    private final LimitedMembershipPlanRepositoryReader planRepositoryReader;

    @Autowired
    public LimitedAbonementMapper(
            final AbonementSeedLoader loader,
            final TraineeRepositoryReader traineeRepositoryReader,
            final LimitedMembershipPlanRepositoryReader planRepositoryReader
    ) {
        this.loader = loader;
        this.traineeRepositoryReader = traineeRepositoryReader;
        this.planRepositoryReader = planRepositoryReader;
    }

    @Override
    public LimitedAbonement map(final LimitedAbonementSeed seed) {
        final AbonementSeed abonementSeed = this.loader.seed(seed.id());
        return new LimitedAbonement(
                abonementSeed.id(),
                abonementSeed.createdAt(),
                abonementSeed.updatedAt(),
                this.fetchTrainee(abonementSeed),
                this.fetchPlan(abonementSeed)
        );
    }

    private Trainee fetchTrainee(final AbonementSeed abonementSeed) {
        return this.traineeRepositoryReader.find(abonementSeed.traineeId())
                .orElseThrow(() -> new NotFoundException("Trainee with id " + abonementSeed.traineeId() + " not found"));
    }

    private LimitedMembershipPlan fetchPlan(final AbonementSeed abonementSeed) {
        return this.planRepositoryReader.find(abonementSeed.membershipPlanId())
                .orElseThrow(() -> new NotFoundException("LimitedMembershipPlan with id " + abonementSeed.membershipPlanId() + " not found"));
    }

}
