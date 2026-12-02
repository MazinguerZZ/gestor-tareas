package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Optional;

/** Un día del calendario. */
public final class Date {
    private final LocalDate day;

    public Date(LocalDate day) {
        this.day = day;
    }

    /** La propia fecha si cae en el día actual; vacío en caso contrario. */
    public Optional<Date> ifDueToday(Clock clock) {
        return day.equals(clock.today()) ? Optional.of(this) : Optional.<Date>empty();
    }
}
