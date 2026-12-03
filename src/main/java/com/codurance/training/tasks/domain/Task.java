package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.TaskRecord;

import java.util.Optional;

/** Algo que hay que hacer. Se identifica por su ID. */
public final class Task {
    private final TaskId id;
    private final Description description;
    private final Date created;
    private boolean done;
    private Optional<Date> deadline = Optional.empty();

    public Task(TaskId id, Description description, Date created) {
        this.id = id;
        this.description = description;
        this.created = created;
    }

    public void check() {
        done = true;
    }

    public void uncheck() {
        done = false;
    }

    public void setDeadline(Date deadline) {
        this.deadline = Optional.of(deadline);
    }

    /** La propia tarea si tiene ese ID; vacío en caso contrario. */
    public Optional<Task> withId(TaskId otherId) {
        return id.equals(otherId) ? Optional.of(this) : Optional.<Task>empty();
    }

    /** La propia tarea si está pendiente y su plazo es hoy; vacío en caso contrario. */
    public Optional<Task> isDueToday(Clock clock) {
        if (done) {
            return Optional.empty();
        }
        return deadline.flatMap(date -> date.ifDueToday(clock)).map(date -> this);
    }

    Optional<Date> deadline() {
        return deadline;
    }

    Date created() {
        return created;
    }

    public TaskRecord toRecord() {
        return new TaskRecord(id.toString(), description.toString(), done);
    }
}
