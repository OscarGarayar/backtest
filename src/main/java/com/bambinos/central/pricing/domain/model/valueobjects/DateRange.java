package com.bambinos.central.pricing.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Embeddable
public class DateRange {
    private LocalDate startDate;
    private LocalDate endDate;

    protected DateRange() {}

    public DateRange(LocalDate startDate, LocalDate endDate){
        if(endDate.isBefore(startDate))
            throw new IllegalArgumentException("End date cannot be before start date");
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public boolean isActive(LocalDate date){
        return (date.isEqual(startDate) || date.isAfter(startDate)) &&
                (date.isEqual(endDate) || date.isBefore(endDate));
    }
}
