package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.ProjectRecord;

/** Puerto por el que el dominio cuenta sus proyectos al exterior. */
public interface ProjectsReport {
    void project(ProjectRecord project);
}
