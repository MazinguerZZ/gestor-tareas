package com.codurance.training.tasks.domain;

/** Nombre que identifica a un proyecto. */
public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectName && value.equals(((ProjectName) other).value);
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
