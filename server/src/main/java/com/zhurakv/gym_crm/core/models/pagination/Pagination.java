package com.zhurakv.gym_crm.core.models.pagination;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public interface Pagination {

    @PositiveOrZero
    long offset();

    @Positive
    int length();

    static Pagination all() {
        return Pagination.of(0, Integer.MAX_VALUE);
    }

    static Pagination of(final long offset, final int length) {
        return new Pagination() {
            @Override
            public long offset() {
                return offset;
            }

            @Override
            public int length() {
                return length;
            }
        };
    }

}
