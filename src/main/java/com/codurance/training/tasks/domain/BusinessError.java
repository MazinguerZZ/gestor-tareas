package com.codurance.training.tasks.domain;

/**
 * Se lanza cuando una orden incumple una regla del negocio.
 * El motivo permite a la infraestructura explicar al usuario qué ha pasado.
 */
public final class BusinessError extends RuntimeException {
    public enum Reason {
        PROJECT_NOT_FOUND, TASK_NOT_FOUND, INVALID_ID, DUPLICATE_ID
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

    public static BusinessError invalidId() {
        return new BusinessError(Reason.INVALID_ID);
    }

    public static BusinessError duplicateId() {
        return new BusinessError(Reason.DUPLICATE_ID);
    }

    public Reason reason() {
        return reason;
    }
}
