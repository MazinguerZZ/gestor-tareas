package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.ProjectRecord;
import com.codurance.training.tasks.records.TaskRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Conjunto de tareas con un nombre. */
final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void delete(TaskId id) {
        tasks.removeIf(task -> task.withId(id).isPresent());
    }

    Optional<Task> find(TaskId id) {
        for (Task task : tasks) {
            Optional<Task> found = task.withId(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    /** El proyecto solo con sus tareas pendientes que vencen hoy; vacío si no tiene ninguna. */
    Optional<ProjectRecord> isDueToday(Clock clock) {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : tasks) {
            task.isDueToday(clock).ifPresent(dueOn -> records.add(dueOn.toRecord()));
        }
        if (records.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ProjectRecord(name.toString(), records));
    }

    ProjectRecord toRecord() {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : tasks) {
            records.add(task.toRecord());
        }
        return new ProjectRecord(name.toString(), records);
    }
}
