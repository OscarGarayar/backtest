package com.bambinos.central.pricing.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.time.LocalDate;

/**
 * Value Object que representa el periodo de validez de un cupón
 */
@Getter
@Embeddable
public class ValidityPeriod {
    private LocalDate startDate;
    private LocalDate endDate;

    protected ValidityPeriod() {}

    public ValidityPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Verifica si el periodo está vigente en una fecha específica
     */
    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    /**
     * Verifica si el periodo está vigente hoy
     */
    public boolean isActiveToday() {
        return isActiveOn(LocalDate.now());
    }
}

