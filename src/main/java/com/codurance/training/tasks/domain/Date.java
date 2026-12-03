package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Optional;

/** Un día del calendario. Se puede ordenar, lo que permite a las vistas ordenar las tareas por fecha. */
public final class Date implements Comparable<Date> {
    private final LocalDate day;

    public Date(LocalDate day) {
        this.day = day;
    }

    /** La propia fecha si cae en el día actual; vacío en caso contrario. */
    public Optional<Date> ifDueToday(Clock clock) {
        return day.equals(clock.today()) ? Optional.of(this) : Optional.<Date>empty();
    }

    @Override
    public int compareTo(Date other) {
        return day.compareTo(other.day);
    }

    /** Forma textual (fecha ISO), pensada solo para la infraestructura. */
    @Override
    public String toString() {
        return day.toString();
    }
}
