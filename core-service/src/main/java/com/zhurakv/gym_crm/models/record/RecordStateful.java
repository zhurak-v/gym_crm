package com.zhurakv.gym_crm.models.record;

import jakarta.validation.constraints.NotNull;

public interface RecordStateful {

    @NotNull
    RecordState state();

    @NotNull
    RecordState setState(final RecordState state);

}
