package com.codurance.training.tasks.records;

import java.util.List;

/** Datos de un grupo de tareas con su título, entregados a la infraestructura. Solo datos, sin comportamiento. */
public final class GroupRecord {
    private final String title;
    private final List<TaskRecord> tasks;

    public GroupRecord(String title, List<TaskRecord> tasks) {
        this.title = title;
        this.tasks = tasks;
    }

    public String getTitle() {
        return title;
    }

    public List<TaskRecord> getTasks() {
        return tasks;
    }
}
