package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.BusinessError;
import com.codurance.training.tasks.domain.Date;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.GroupsReport;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.Clock;
import com.codurance.training.tasks.domain.View;
import com.codurance.training.tasks.domain.ViewByCreationDate;
import com.codurance.training.tasks.domain.ViewByDeadline;
import com.codurance.training.tasks.domain.ViewByProject;
import com.codurance.training.tasks.records.GroupRecord;
import com.codurance.training.tasks.records.TaskRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Punto de entrada de la aplicación y única clase que conoce la consola (infraestructura):
 * lee los comandos, los traduce a llamadas al dominio y escribe los resultados.
 * Aquí sí se usan tipos primitivos, porque es la frontera con el exterior.
 */
public final class TaskList {
    private static final String QUIT = "quit";
    private static final String ID_OPTION = "--id ";

    private final Projects projects;
    private final BufferedReader input;
    private final PrintWriter output;
    private final Map<String, View> views = new HashMap<>();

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
        this.projects = new Projects(clock);
        views.put("by project", new ViewByProject());
        views.put("by date", new ViewByCreationDate());
        views.put("by deadline", new ViewByDeadline());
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
            if (command == null || command.equals(QUIT)) {
                break;
            }
            try {
                execute(command);
            } catch (MalformedCommand e) {
                output.printf("I could not understand \"%s\". Type \"help\" to see the commands.", command);
                output.println();
            }
        }
    }

    private void execute(String commandLine) {
        String[] commandAndRest = commandLine.split(" ", 2);
        String command = commandAndRest[0];
        switch (command) {
            case "view":
                view(argumentOf(commandAndRest));
                break;
            case "add":
                add(argumentOf(commandAndRest));
                break;
            case "check":
                check(argumentOf(commandAndRest));
                break;
            case "uncheck":
                uncheck(argumentOf(commandAndRest));
                break;
            case "deadline":
                deadline(argumentOf(commandAndRest));
                break;
            case "today":
                today();
                break;
            case "delete":
                delete(argumentOf(commandAndRest));
                break;
            case "help":
                help();
                break;
            default:
                unknownCommand(command);
                break;
        }
    }

    /** El texto que acompaña al comando; si falta, el comando está mal formado. */
    private static String argumentOf(String[] commandAndRest) {
        if (commandAndRest.length < 2 || commandAndRest[1].isEmpty()) {
            throw new MalformedCommand();
        }
        return commandAndRest[1];
    }

    /** Divide el texto en exactamente ese número de partes; si faltan, el comando está mal formado. */
    private static String[] split(String text, int parts) {
        String[] result = text.split(" ", parts);
        if (result.length < parts || result[parts - 1].isEmpty()) {
            throw new MalformedCommand();
        }
        return result;
    }

    private void view(String criterion) {
        View view = views.get(criterion);
        if (view == null) {
            output.printf("I don't know what the view \"%s\" is.", criterion);
            output.println();
            return;
        }
        projects.report(view, new Console());
    }

    private void today() {
        projects.reportDueToday(new Console());
    }

    private void add(String commandLine) {
        String[] subcommandAndRest = split(commandLine, 2);
        String subcommand = subcommandAndRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandAndRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectAndTask = split(subcommandAndRest[1], 2);
            if (projectAndTask[1].startsWith(ID_OPTION)) {
                String[] idAndDescription = split(projectAndTask[1].substring(ID_OPTION.length()), 2);
                addTask(projectAndTask[0], idAndDescription[0], idAndDescription[1]);
            } else {
                addTask(projectAndTask[0], projectAndTask[1]);
            }
        } else {
            throw new MalformedCommand();
        }
    }

    private void addProject(String name) {
        projects.addProject(new ProjectName(name));
    }

    private void addTask(String project, String description) {
        try {
            projects.addTask(new ProjectName(project), new Description(description));
        } catch (BusinessError e) {
            showError(e, project, "");
        }
    }

    private void addTask(String project, String id, String description) {
        try {
            projects.addTask(new ProjectName(project), new TaskId(id), new Description(description));
        } catch (BusinessError e) {
            showError(e, project, id);
        }
    }

    private void check(String id) {
        withTask(id, projects::check);
    }

    private void uncheck(String id) {
        withTask(id, projects::uncheck);
    }

    private void delete(String id) {
        withTask(id, projects::delete);
    }

    private void deadline(String commandLine) {
        String[] idAndDate = split(commandLine, 2);
        LocalDate day;
        try {
            day = LocalDate.parse(idAndDate[1]);
        } catch (DateTimeParseException e) {
            throw new MalformedCommand();
        }
        withTask(idAndDate[0], id -> projects.setDeadline(id, new Date(day)));
    }

    /** Ejecuta la acción sobre la tarea con ese ID y, si falla, explica el motivo al usuario. */
    private void withTask(String id, Consumer<TaskId> action) {
        try {
            action.accept(new TaskId(id));
        } catch (BusinessError e) {
            showError(e, "", id);
        }
    }

    private void showError(BusinessError error, String project, String id) {
        switch (error.reason()) {
            case PROJECT_NOT_FOUND:
                output.printf("Could not find a project with the name \"%s\".", project);
                break;
            case TASK_NOT_FOUND:
                output.printf("Could not find a task with an ID of %s.", id);
                break;
            case INVALID_ID:
                output.printf("\"%s\" is not a valid task ID. Use only letters and digits.", id);
                break;
            case DUPLICATE_ID:
                output.printf("There is already a task with an ID of %s.", id);
                break;
            default:
                throw error;
        }
        output.println();
    }

    private void help() {
        output.println("Commands:");
        output.println("  view by project");
        output.println("  view by date");
        output.println("  view by deadline");
        output.println("  add project <project name>");
        output.println("  add task <project name> [--id <task ID>] <task description>");
        output.println("  check <task ID>");
        output.println("  uncheck <task ID>");
        output.println("  deadline <task ID> <yyyy-MM-dd>");
        output.println("  today");
        output.println("  delete <task ID>");
        output.println();
    }

    private void unknownCommand(String command) {
        output.printf("I don't know what the command \"%s\" is.", command);
        output.println();
    }

    /** Señala que el texto escrito por el usuario no es un comando completo y válido. */
    private static final class MalformedCommand extends RuntimeException {
    }

    /** Escribe en la consola los grupos de tareas que le entrega el dominio. */
    private final class Console implements GroupsReport {
        @Override
        public void group(GroupRecord group) {
            output.println(group.getTitle());
            for (TaskRecord task : group.getTasks()) {
                output.printf("    [%c] %s: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
            }
            output.println();
        }
    }
}
