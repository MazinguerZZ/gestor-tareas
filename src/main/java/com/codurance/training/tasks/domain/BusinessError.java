package com.codurance.training.tasks.domain;

/**
 * Se lanza cuando una orden incumple una regla del negocio.
 * El motivo permite a la infraestructura explicar al usuario qué ha pasado.
 */
public final class BusinessError extends RuntimeException {
    public enum Reason {
        PROJECT_NOT_FOUND, TASK_NOT_FOUND
    }

    private final Reason reason;

    private BusinessError(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public static BusinessError projectNotFound() {
        return new BusinessError(Reason.PROJECT_NOT_FOUND);
    }

    public static BusinessError taskNotFound() {
        return new BusinessError(Reason.TASK_NOT_FOUND);
    }

    public Reason reason() {
        return reason;
    }
}
