package com.codurance.training.tasks.domain;

import java.util.regex.Pattern;

/** Identifica una tarea. Solo admite letras y dígitos: sin espacios ni caracteres especiales. */
public final class TaskId {
    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9]+");

    private final String value;

    public TaskId(String value) {
        if (!VALID.matcher(value).matches()) {
            throw BusinessError.invalidId();
        }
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
