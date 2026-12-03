package com.codurance.training.tasks.domain;

/** Un grupo por proyecto, en el orden en que se crearon los proyectos. */
public final class ViewByProject implements View {
    @Override
    public void report(Projects projects, GroupsReport report) {
        projects.forEachProject(project -> report.group(project.toRecord()));
    }
}
