package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.records.GroupRecord;

/** Puerto por el que el dominio cuenta grupos de tareas al exterior. */
public interface GroupsReport {
    void group(GroupRecord group);
}
