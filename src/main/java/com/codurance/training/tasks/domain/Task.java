package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.TaskRecord;

import java.util.Optional;

/** Algo que hay que hacer. Se identifica por su ID. */
public final class Task {
    private final TaskId id;
    private final Description description;
    private boolean done;

    public Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
    }

    public void check() {
        done = true;
    }

    public void uncheck() {
        done = false;
    }

    /** La propia tarea si tiene ese ID; vacío en caso contrario. */
    public Optional<Task> withId(TaskId otherId) {
        return id.equals(otherId) ? Optional.of(this) : Optional.<Task>empty();
    }

    public TaskRecord toRecord() {
        return new TaskRecord(id.toString(), description.toString(), done);
    }
}
