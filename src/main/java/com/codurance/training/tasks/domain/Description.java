package com.codurance.training.tasks.domain;

/** Texto que describe una tarea. */
public final class Description {
    private final String value;

    public Description(String value) {
        this.value = value;
    }

    /** Forma textual, pensada solo para la infraestructura. */
    @Override
    public String toString() {
        return value;
    }
}
