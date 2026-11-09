package com.zhurakv.gym_crm.core.models.pagination;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public interface Pagination {

    @PositiveOrZero
    long offset();

    @Positive
    int length();

}
