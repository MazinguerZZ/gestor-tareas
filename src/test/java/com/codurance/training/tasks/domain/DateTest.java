package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.time.LocalDate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DateTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 2);

    @Test
    public void isTodayIfItFallsOnTheCurrentDay() {
        assertThat(new Date(DAY).ifDueToday(() -> DAY).isPresent(), is(true));
    }

    @Test
    public void isNotTodayIfItFallsOnAnotherDay() {
        assertThat(new Date(DAY).ifDueToday(() -> DAY.plusDays(1)).isPresent(), is(false));
    }
}
