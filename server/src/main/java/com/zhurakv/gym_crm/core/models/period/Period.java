package com.zhurakv.gym_crm.core.models.period;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.time.Instant;
import java.time.LocalDate;

public class Period extends AbstractEntity<Long> {

    private final LocalDate startDate;
    private LocalDate endDate;

    public Period(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final LocalDate startDate,
            final LocalDate endDate
    ) {
        super(id, createdAt, updatedAt);
        this.startDate = startDate;
        this.endDate = validateEnd(startDate, endDate);
    }

    public Period(
            final Long id,
            final LocalDate startDate,
            final LocalDate endDate
    ) {
        super(id);
        this.startDate = startDate;
        this.endDate = validateEnd(startDate, endDate);
    }

    public Period(final Long id, final LocalDate startDate) {
        this(id, startDate, null);
    }

    public LocalDate startDate() {
        return this.startDate;
    }

    public LocalDate endDate() {
        return this.endDate;
    }

    public boolean isOpen() {
        return this.endDate == null;
    }

    public void close(final LocalDate endDate) {
        this.endDate = validateEnd(this.startDate, endDate);
        this.setUpdatedAt(Instant.now());
    }

    public boolean contains(final LocalDate date) {
        return !date.isBefore(this.startDate)
                && (this.endDate == null || !date.isAfter(this.endDate));
    }

    public boolean overlaps(final LocalDate from, final LocalDate to) {
        final LocalDate end = this.endDate == null ? LocalDate.MAX : this.endDate;
        return !from.isAfter(end) && !to.isBefore(this.startDate);
    }

    private static LocalDate validateEnd(
            final LocalDate startDate,
            final LocalDate endDate
    ) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "endDate must not be before startDate"
            );
        }
        return endDate;
    }
}