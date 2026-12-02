package com.codurance.training.tasks.records;

/** Datos de una tarea que se entregan a la infraestructura. Solo datos, sin comportamiento. */
public final class TaskRecord {
    private final String id;
    private final String description;
    private final boolean done;

    public TaskRecord(String id, String description, boolean done) {
        this.id = id;
        this.description = description;
        this.done = done;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDone() {
        return done;
    }
}
