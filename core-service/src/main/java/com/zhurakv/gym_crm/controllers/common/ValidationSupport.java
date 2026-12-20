package com.zhurakv.gym_crm.controllers.common;

import com.zhurakv.gym_crm.models.exceptions.ValidationException;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Shared validation helpers for controller query and request parameters.
 */
public final class ValidationSupport {

    private ValidationSupport() {
    }

    public static void requireValidDateRange(
            final LocalDate from,
            final LocalDate to,
            final String fromField,
            final String toField
    ) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException(fromField, "must not be after " + toField);
        }
    }

    public static void requireValidInstantRange(
            final Instant startedAt,
            final Instant finishedAt,
            final String startField,
            final String endField
    ) {
        if (startedAt != null && finishedAt != null && !startedAt.isBefore(finishedAt)) {
            throw new ValidationException(startField, "must be before " + endField);
        }
    }

}
