package com.codurance.training.tasks.domain;

/** Una forma de agrupar y ordenar las tareas. Para añadir una nueva basta con implementar esta interfaz. */
public interface View {
    void report(Projects projects, GroupsReport report);
}
