package com.codurance.training.tasks.domain;

import java.time.LocalDate;

/** Un día del calendario. */
public final class Date {
    private final LocalDate day;

    public Date(LocalDate day) {
        this.day = day;
    }
}
