package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskIdTest {
    @Test
    public void twoIdsWithTheSameValueAreEqual() {
        assertThat(new TaskId("7"), is(new TaskId("7")));
        assertThat(new TaskId("7").hashCode(), is(new TaskId("7").hashCode()));
    }

    @Test
    public void acceptsLettersAndDigits() {
        new TaskId("Tarea2");
    }

    @Test(expected = BusinessError.class)
    public void rejectsSpaces() {
        new TaskId("comprar pan");
    }

    @Test(expected = BusinessError.class)
    public void rejectsSpecialCharacters() {
        new TaskId("comprar-pan");
    }
}
