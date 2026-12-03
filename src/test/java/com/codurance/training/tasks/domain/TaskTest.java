package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.time.LocalDate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);
    private final Clock clock = () -> TODAY;
    private final Task task = new Task(new TaskId("1"), new Description("tarea"), new Date(TODAY));

    @Test
    public void aPendingTaskWithDeadlineTodayIsDueToday() {
        task.setDeadline(new Date(TODAY));

        assertThat(task.isDueToday(clock).isPresent(), is(true));
    }

    @Test
    public void aDoneTaskIsNotDueToday() {
        task.setDeadline(new Date(TODAY));
        task.check();

        assertThat(task.isDueToday(clock).isPresent(), is(false));
    }
}
