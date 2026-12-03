package com.codurance.training.tasks;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

public final class ApplicationTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);


    @Test
    public void showsHelp() {
        assertEquals(output(
                "Commands:",
                "  view by project",
                "  view by date",
                "  view by deadline",
                "  add project <project name>",
                "  add task <project name> [--id <task ID>] <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <yyyy-MM-dd>",
                "  today",
                "  delete <task ID>",
                ""),
                execute("help"));
    }

    @Test
    public void showsTasksGroupedByProject() {
        assertEquals(output(
                "casa",
                "    [ ] 1: Comprar pan",
                "    [ ] 2: Barrer",
                "",
                "trabajo",
                "    [ ] 3: Enviar informe",
                ""),
                execute("add project casa", "add task casa Comprar pan", "add task casa Barrer", "add project trabajo", "add task trabajo Enviar informe", "view by project"));
    }

    @Test
    public void checksAndUnchecksATask() {
        assertEquals(output(
                "casa",
                "    [x] 1: Comprar pan",
                "",
                "casa",
                "    [ ] 1: Comprar pan",
                ""),
                execute("add project casa", "add task casa Comprar pan", "check 1", "view by project", "uncheck 1", "view by project"));
    }

    @Test
    public void warnsIfTheTaskDoesNotExist() {
        assertEquals(output(
                "Could not find a task with an ID of 42."),
                execute("check 42"));
    }

    @Test
    public void warnsIfTheProjectDoesNotExist() {
        assertEquals(output(
                "Could not find a project with the name \"nada\"."),
                execute("add task nada Algo"));
    }

    @Test
    public void warnsIfTheViewDoesNotExist() {
        assertEquals(output("I don't know what the view \"by color\" is."), execute("view by color"));
    }

    @Test
    public void setsADeadlineOnATask() {
        assertEquals("", execute("add project casa", "add task casa Comprar pan", "deadline 1 2026-12-24"));
    }

    @Test
    public void warnsIfTheTaskDoesNotExistOnDeadline() {
        assertEquals(output(
                "Could not find a task with an ID of 42."),
                execute("deadline 42 2026-12-24"));
    }

    @Test
    public void todayShowsOnlyPendingTasksDueToday() {
        assertEquals(output(
                "casa",
                "    [ ] 1: Hoy",
                ""),
                execute("add project casa", "add task casa Hoy", "add task casa Hecha", "add task casa Manana", "add task casa Sin plazo", "deadline 1 2026-12-02", "deadline 2 2026-12-02", "deadline 3 2026-12-03", "check 2", "today"));
    }

    @Test
    public void createsATaskWithACustomId() {
        assertEquals(output(
                "casa",
                "    [ ] 1: Barrer",
                "    [x] pan: Comprar pan",
                ""),
                execute("add project casa", "add task casa Barrer", "add task casa --id pan Comprar pan", "check pan", "view by project"));
    }

    @Test
    public void rejectsIdsWithSpecialCharacters() {
        assertEquals(output(
                "\"comprar-pan\" is not a valid task ID. Use only letters and digits.",
                "\"a_b\" is not a valid task ID. Use only letters and digits.",
                "casa",
                ""),
                execute("add project casa", "add task casa --id comprar-pan Algo", "check a_b", "view by project"));
    }

    @Test
    public void rejectsADuplicateId() {
        assertEquals(output(
                "There is already a task with an ID of pan."),
                execute("add project casa", "add task casa --id pan Comprar pan", "add task casa --id pan Otra"));
    }

    @Test
    public void deletesATask() {
        assertEquals(output(
                "casa",
                "    [ ] 2: Barrer",
                ""),
                execute("add project casa", "add task casa Comprar pan", "add task casa Barrer", "delete 1", "view by project"));
    }

    @Test
    public void warnsIfTheTaskDoesNotExistOnDelete() {
        assertEquals(output(
                "Could not find a task with an ID of 42."),
                execute("delete 42"));
    }

    @Test
    public void viewByDateGroupsTasksByCreationDate() {
        assertEquals(output(
                "2026-12-02",
                "    [ ] 1: Comprar pan",
                "    [ ] 2: Enviar informe",
                "    [x] 3: Barrer",
                ""),
                execute("add project casa", "add project trabajo", "add task casa Comprar pan", "add task trabajo Enviar informe", "add task casa Barrer", "check 3", "view by date"));
    }

    @Test
    public void viewByDeadlineSortsByDeadlineAndLeavesTasksWithoutOneLast() {
        assertEquals(output(
                "2026-12-03",
                "    [ ] 2: Enviar informe",
                "",
                "2026-12-24",
                "    [ ] 1: Comprar pan",
                "    [ ] 4: Fregar",
                "",
                "No deadline",
                "    [ ] 3: Barrer",
                ""),
                execute("add project casa", "add task casa Comprar pan", "add task casa Enviar informe", "add task casa Barrer", "add task casa Fregar", "deadline 1 2026-12-24", "deadline 2 2026-12-03", "deadline 4 2026-12-24", "view by deadline"));
    }

    @Test
    public void warnsAboutIncompleteOrUnknownCommands() {
        assertEquals(output(
                "I could not understand \"view\". Type \"help\" to see the commands.",
                "I could not understand \"delete\". Type \"help\" to see the commands.",
                "I could not understand \"add task casa\". Type \"help\" to see the commands.",
                "I could not understand \"add task casa --id uno\". Type \"help\" to see the commands.",
                "I could not understand \"add color rojo\". Type \"help\" to see the commands."),
                execute("view", "delete", "add task casa", "add task casa --id uno", "add color rojo"));
    }

    @Test
    public void warnsAboutAnInvalidDeadline() {
        assertEquals(output("I could not understand \"deadline 1 mañana\". Type \"help\" to see the commands."),
                execute("add project casa", "add task casa Comprar pan", "deadline 1 mañana"));
    }

    /** Ejecuta los comandos (seguidos de "quit") y devuelve lo que sale por consola, sin los "> " de espera. */
    private static String execute(String... commands) {
        StringWriter console = new StringWriter();
        String input = String.join(lineSeparator(), commands) + lineSeparator() + "quit" + lineSeparator();
        new TaskList(new BufferedReader(new StringReader(input)), new PrintWriter(console), () -> TODAY).run();
        return console.toString().replaceAll("(?m)^(> )+", "");
    }

    private static String output(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }
}
