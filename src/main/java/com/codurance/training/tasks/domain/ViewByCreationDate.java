package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.GroupRecord;
import com.codurance.training.tasks.records.TaskRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/** Un grupo por fecha de creación, de la más antigua a la más nueva. Dentro de cada grupo, por orden de creación. */
public final class ViewByCreationDate implements View {
    @Override
    public void report(Projects projects, GroupsReport report) {
        SortedMap<Date, List<TaskRecord>> groups = new TreeMap<>();
        projects.forEachTask(task ->
                groups.computeIfAbsent(task.created(), date -> new ArrayList<>()).add(task.toRecord()));
        for (Map.Entry<Date, List<TaskRecord>> group : groups.entrySet()) {
            report.group(new GroupRecord(group.getKey().toString(), group.getValue()));
        }
    }
}
