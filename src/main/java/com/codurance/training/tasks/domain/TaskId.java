package com.codurance.training.tasks.domain;

/** Identifica una tarea. */
public final class TaskId {
    private final String value;

    public TaskId(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    /** Forma textual, pensada solo para la infraestructura. */
    @Override
    public String toString() {
        return value;
    }
}
