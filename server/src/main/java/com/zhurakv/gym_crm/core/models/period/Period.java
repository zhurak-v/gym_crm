package com.zhurakv.gym_crm.core.models.period;

import java.time.LocalDate;
import java.util.Objects;

public record Period(
        LocalDate startDate,
        LocalDate endDate
) {
    public Period {
        Objects.requireNonNull(startDate, "startDate must not be null");

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "endDate must not be before startDate"
            );
        }
    }

    public Period(final LocalDate startDate) {
        this(startDate, null);
    }

    public boolean isOpen() {
        return this.endDate == null;
    }

    public Period close(final LocalDate endDate) {
        Objects.requireNonNull(endDate, "endDate must not be null");
        return new Period(this.startDate, endDate);
    }

    public boolean contains(final LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");

        return !date.isBefore(this.startDate)
                && (this.endDate == null || !date.isAfter(this.endDate));
    }

    public boolean overlaps(final LocalDate from, final LocalDate to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");

        if (to.isBefore(from)) {
            throw new IllegalArgumentException(
                    "to must not be before from"
            );
        }

        return (this.endDate == null || !from.isAfter(this.endDate))
                && !to.isBefore(this.startDate);
    }

}