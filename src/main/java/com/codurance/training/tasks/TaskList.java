package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.BusinessError;
import com.codurance.training.tasks.domain.Date;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.ProjectsReport;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.Clock;
import com.codurance.training.tasks.records.ProjectRecord;
import com.codurance.training.tasks.records.TaskRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;

/**
 * Punto de entrada de la aplicación y única clase que conoce la consola (infraestructura):
 * lee los comandos, los traduce a llamadas al dominio y escribe los resultados.
 * Aquí sí se usan tipos primitivos, porque es la frontera con el exterior.
 */
public final class TaskList {
    private static final String QUIT = "quit";

    private final Projects projects = new Projects();
    private final BufferedReader input;
    private final PrintWriter output;
    private final Clock clock;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out));
    }

    public TaskList(BufferedReader input, PrintWriter output) {
        this(input, output, () -> LocalDate.now());
    }

    public TaskList(BufferedReader input, PrintWriter output, Clock clock) {
        this.input = input;
        this.output = output;
        this.clock = clock;
    }

    public void run() {
        while (true) {
            output.print("> ");
            output.flush();
            String command;
            try {
                command = input.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandAndRest = commandLine.split(" ", 2);
        String command = commandAndRest[0];
        switch (command) {
            case "show":
                show();
                break;
            case "add":
                add(commandAndRest[1]);
                break;
            case "check":
                check(commandAndRest[1]);
                break;
            case "uncheck":
                uncheck(commandAndRest[1]);
                break;
            case "deadline":
                deadline(commandAndRest[1]);
                break;
            case "today":
                today();
                break;
            case "help":
                help();
                break;
            default:
                unknownCommand(command);
                break;
        }
    }

    private void show() {
        projects.report(new Console());
    }

    private void today() {
        projects.reportDueToday(clock, new Console());
    }

    private void add(String commandLine) {
        String[] subcommandAndRest = commandLine.split(" ", 2);
        String subcommand = subcommandAndRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandAndRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectAndTask = subcommandAndRest[1].split(" ", 2);
            addTask(projectAndTask[0], projectAndTask[1]);
        }
    }

    private void addProject(String name) {
        projects.addProject(new ProjectName(name));
    }

    private void addTask(String project, String description) {
        try {
            projects.addTask(new ProjectName(project), new Description(description));
        } catch (BusinessError e) {
            output.printf("Could not find a project with the name \"%s\".", project);
            output.println();
        }
    }

    private void check(String idText) {
        int id = Integer.parseInt(idText);
        try {
            projects.check(new TaskId(Integer.toString(id)));
        } catch (BusinessError e) {
            taskNotFound(id);
        }
    }

    private void uncheck(String idText) {
        int id = Integer.parseInt(idText);
        try {
            projects.uncheck(new TaskId(Integer.toString(id)));
        } catch (BusinessError e) {
            taskNotFound(id);
        }
    }

    private void deadline(String commandLine) {
        String[] idAndDate = commandLine.split(" ", 2);
        int id = Integer.parseInt(idAndDate[0]);
        try {
            projects.setDeadline(new TaskId(Integer.toString(id)), new Date(LocalDate.parse(idAndDate[1])));
        } catch (BusinessError e) {
            taskNotFound(id);
        }
    }

    private void taskNotFound(int id) {
        output.printf("Could not find a task with an ID of %d.", id);
        output.println();
    }

    private void help() {
        output.println("Commands:");
        output.println("  show");
        output.println("  add project <project name>");
        output.println("  add task <project name> <task description>");
        output.println("  check <task ID>");
        output.println("  uncheck <task ID>");
        output.println("  deadline <task ID> <yyyy-MM-dd>");
        output.println("  today");
        output.println();
    }

    private void unknownCommand(String command) {
        output.printf("I don't know what the command \"%s\" is.", command);
        output.println();
    }

    /** Escribe en la consola los proyectos que le entrega el dominio. */
    private final class Console implements ProjectsReport {
        @Override
        public void project(ProjectRecord project) {
            output.println(project.getName());
            for (TaskRecord task : project.getTasks()) {
                output.printf("    [%c] %s: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
            }
            output.println();
        }
    }
}
