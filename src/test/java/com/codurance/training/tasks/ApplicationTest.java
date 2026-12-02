package com.codurance.training.tasks;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

public final class ApplicationTest {

    @Test
    public void showsHelp() {
        assertEquals(output(
                "Commands:",
                "  show",
                "  add project <project name>",
                "  add task <project name> <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <yyyy-MM-dd>",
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
                execute("add project casa", "add task casa Comprar pan", "add task casa Barrer", "add project trabajo", "add task trabajo Enviar informe", "show"));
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
                execute("add project casa", "add task casa Comprar pan", "check 1", "show", "uncheck 1", "show"));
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
    public void setsADeadlineOnATask() {
        assertEquals("", execute("add project casa", "add task casa Comprar pan", "deadline 1 2026-12-24"));
    }

    @Test
    public void warnsIfTheTaskDoesNotExistOnDeadline() {
        assertEquals(output(
                "Could not find a task with an ID of 42."),
                execute("deadline 42 2026-12-24"));
    }

    /** Ejecuta los comandos (seguidos de "quit") y devuelve lo que sale por consola, sin los "> " de espera. */
    private static String execute(String... commands) {
        StringWriter console = new StringWriter();
        String input = String.join(lineSeparator(), commands) + lineSeparator() + "quit" + lineSeparator();
        new TaskList(new BufferedReader(new StringReader(input)), new PrintWriter(console)).run();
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
