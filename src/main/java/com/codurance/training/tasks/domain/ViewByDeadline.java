package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.GroupRecord;
import com.codurance.training.tasks.records.TaskRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/** Un grupo por plazo, del más cercano al más lejano, y al final las tareas que no tienen plazo. */
public final class ViewByDeadline implements View {
    private static final String NO_DEADLINE = "No deadline";

    @Override
    public void report(Projects projects, GroupsReport report) {
        SortedMap<Date, List<TaskRecord>> groups = new TreeMap<>();
        List<TaskRecord> noDeadline = new ArrayList<>();
        projects.forEachTask(task -> {
            Optional<Date> deadline = task.deadline();
            if (deadline.isPresent()) {
                groups.computeIfAbsent(deadline.get(), date -> new ArrayList<>()).add(task.toRecord());
            } else {
                noDeadline.add(task.toRecord());
            }
        });
        for (Map.Entry<Date, List<TaskRecord>> group : groups.entrySet()) {
            report.group(new GroupRecord(group.getKey().toString(), group.getValue()));
        }
        if (!noDeadline.isEmpty()) {
            report.group(new GroupRecord(NO_DEADLINE, noDeadline));
        }
    }
}
