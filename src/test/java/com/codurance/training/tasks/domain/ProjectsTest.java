package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.GroupRecord;
import com.codurance.training.tasks.records.TaskRecord;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public final class ProjectsTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);
    private final Projects projects = new Projects(() -> TODAY);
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

        projects.report(new ViewByProject(), report);

        assertThat(report.lines, contains("a", "[ ] 2 segunda", "b", "[ ] 1 primera"));
    }

    @Test
    public void checksAndUnchecksATask() {
        create("a", "tarea");

        projects.check(new TaskId("1"));
        projects.report(new ViewByProject(), report);
        projects.uncheck(new TaskId("1"));
        projects.report(new ViewByProject(), report);

        assertThat(report.lines, contains("a", "[x] 1 tarea", "a", "[ ] 1 tarea"));
    }

    @Test(expected = BusinessError.class)
    public void rejectsCheckingAnUnknownTask() {
        projects.check(new TaskId("1"));
    }

    @Test
    public void reportsOnlyPendingTasksDueToday() {
        create("a", "hoy", "manana");
        create("b", "sin plazo");
        projects.setDeadline(new TaskId("1"), new Date(TODAY));
        projects.setDeadline(new TaskId("2"), new Date(TODAY.plusDays(1)));

        projects.reportDueToday(report);

        assertThat(report.lines, contains("a", "[ ] 1 hoy"));
    }

    @Test
    public void skipsNumbersTakenByCustomIds() {
        create("a");
        projects.addTask(new ProjectName("a"), new TaskId("1"), new Description("personalizada"));
        projects.addTask(new ProjectName("a"), new Description("automatica"));

        projects.report(new ViewByProject(), report);

        assertThat(report.lines, contains("a", "[ ] 1 personalizada", "[ ] 2 automatica"));
    }

    @Test(expected = BusinessError.class)
    public void rejectsADuplicateId() {
        create("a");
        projects.addTask(new ProjectName("a"), new TaskId("1"), new Description("tarea"));

        projects.addTask(new ProjectName("a"), new TaskId("1"), new Description("otra"));
    }

    @Test
    public void deletesATaskAndKeepsTheOthers() {
        create("a", "primera", "segunda");

        projects.delete(new TaskId("1"));
        projects.report(new ViewByProject(), report);

        assertThat(report.lines, contains("a", "[ ] 2 segunda"));
    }

    @Test
    public void groupsByCreationDateOldestFirst() {
        LocalDate[] day = {TODAY.minusDays(1)};
        Projects withClock = new Projects(() -> day[0]);
        withClock.addProject(new ProjectName("a"));
        withClock.addTask(new ProjectName("a"), new Description("primera"));
        day[0] = TODAY;
        withClock.addTask(new ProjectName("a"), new Description("segunda"));
        day[0] = TODAY.minusDays(1);
        withClock.addTask(new ProjectName("a"), new Description("tercera"));

        withClock.report(new ViewByCreationDate(), report);

        assertThat(report.lines, contains("2026-12-01", "[ ] 1 primera", "[ ] 3 tercera", "2026-12-02", "[ ] 2 segunda"));
    }

    @Test
    public void groupsByDeadlineAndLeavesTasksWithoutOneLast() {
        create("a", "lejana", "sin plazo", "cercana");
        projects.setDeadline(new TaskId("1"), new Date(TODAY.plusDays(9)));
        projects.setDeadline(new TaskId("3"), new Date(TODAY.plusDays(1)));

        projects.report(new ViewByDeadline(), report);

        assertThat(report.lines, contains("2026-12-03", "[ ] 3 cercana", "2026-12-11", "[ ] 1 lejana",
                "No deadline", "[ ] 2 sin plazo"));
    }

    private static final class Report implements GroupsReport {
        final List<String> lines = new ArrayList<>();

        @Override
        public void group(GroupRecord group) {
            lines.add(group.getTitle());
            for (TaskRecord task : group.getTasks()) {
                lines.add((task.isDone() ? "[x] " : "[ ] ") + task.getId() + " " + task.getDescription());
            }
        }
    }
}
