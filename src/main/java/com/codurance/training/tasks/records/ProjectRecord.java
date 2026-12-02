package com.codurance.training.tasks.records;

import java.util.List;

/** Datos de un proyecto y sus tareas, entregados a la infraestructura. Solo datos, sin comportamiento. */
public final class ProjectRecord {
    private final String name;
    private final List<TaskRecord> tasks;

    public ProjectRecord(String name, List<TaskRecord> tasks) {
        this.name = name;
        this.tasks = tasks;
    }

    public String getName() {
        return name;
    }

    public List<TaskRecord> getTasks() {
        return tasks;
    }
}
