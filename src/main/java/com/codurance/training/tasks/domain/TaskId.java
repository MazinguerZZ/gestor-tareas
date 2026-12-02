package com.codurance.training.tasks.domain;

/** Identifica una tarea. */
public final class TaskId {
    private final long value;

    public TaskId(long value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value == ((TaskId) other).value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    /** Forma textual, pensada solo para la infraestructura. */
    @Override
    public String toString() {
        return Long.toString(value);
    }
}
