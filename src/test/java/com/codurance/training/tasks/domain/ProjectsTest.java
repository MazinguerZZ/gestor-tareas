package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.ProjectRecord;
import com.codurance.training.tasks.records.TaskRecord;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public final class ProjectsTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);
    private final Projects projects = new Projects();
    private final Report report = new Report();

    private void create(String project, String... tasks) {
        projects.addProject(new ProjectName(project));
        for (String task : tasks) {
            projects.addTask(new ProjectName(project), new Description(task));
        }
    }

    @Test
    public void assignsSequentialIdsAcrossProjects() {
        create("a");
        create("b", "primera");
        projects.addTask(new ProjectName("a"), new Description("segunda"));

        projects.report(report);

        assertThat(report.lines, contains("a", "[ ] 2 segunda", "b", "[ ] 1 primera"));
    }

    @Test
    public void checksAndUnchecksATask() {
        create("a", "tarea");

        projects.check(new TaskId(1));
        projects.report(report);
        projects.uncheck(new TaskId(1));
        projects.report(report);

        assertThat(report.lines, contains("a", "[x] 1 tarea", "a", "[ ] 1 tarea"));
    }

    @Test(expected = BusinessError.class)
    public void rejectsCheckingAnUnknownTask() {
        projects.check(new TaskId(1));
    }

    private static final class Report implements ProjectsReport {
        final List<String> lines = new ArrayList<>();

        @Override
        public void project(ProjectRecord project) {
            lines.add(project.getName());
            for (TaskRecord task : project.getTasks()) {
                lines.add((task.isDone() ? "[x] " : "[ ] ") + task.getId() + " " + task.getDescription());
            }
        }
    }
}
