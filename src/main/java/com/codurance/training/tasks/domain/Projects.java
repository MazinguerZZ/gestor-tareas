package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** Raíz del modelo: conoce todos los proyectos y sus tareas, reparte los IDs y ejecuta las órdenes. */
public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final Clock clock;
    private long lastId = 0;

    public Projects(Clock clock) {
        this.clock = clock;
    }

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    /** Agrega una tarea cuyo ID es el siguiente número libre. */
    public void addTask(ProjectName projectName, Description description) {
        Project project = findProject(projectName);
        lastId++;
        TaskId id = new TaskId(Long.toString(lastId));
        while (locateTask(id).isPresent()) {
            lastId++;
            id = new TaskId(Long.toString(lastId));
        }
        project.add(new Task(id, description));
    }

    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = findProject(projectName);
        if (locateTask(id).isPresent()) {
            throw BusinessError.duplicateId();
        }
        project.add(new Task(id, description));
    }

    public void check(TaskId id) {
        findTask(id).check();
    }

    public void uncheck(TaskId id) {
        findTask(id).uncheck();
    }

    public void setDeadline(TaskId id, Date deadline) {
        findTask(id).setDeadline(deadline);
    }

    public void delete(TaskId id) {
        findTask(id);
        for (Project project : projects.values()) {
            project.delete(id);
        }
    }

    public void report(View view, GroupsReport report) {
        view.report(this, report);
    }

    public void reportDueToday(GroupsReport report) {
        for (Project project : projects.values()) {
            project.isDueToday(clock).ifPresent(report::group);
        }
    }

    void forEachProject(Consumer<Project> action) {
        projects.values().forEach(action);
    }

    private Project findProject(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw BusinessError.projectNotFound();
        }
        return project;
    }

    private Task findTask(TaskId id) {
        return locateTask(id).orElseThrow(BusinessError::taskNotFound);
    }

    private Optional<Task> locateTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> found = project.find(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }
}
