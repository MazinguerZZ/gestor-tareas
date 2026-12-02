package com.codurance.training.tasks;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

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

    /** Ejecuta los comandos (seguidos de "quit") y devuelve lo que sale por consola, sin los "> " de espera. */
    private static String execute(String... commands) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input(commands).getBytes("UTF-8")));
            System.setOut(new PrintStream(console, true, "UTF-8"));
            new TaskList().run();
            System.out.flush();
            return console.toString("UTF-8").replaceAll("(?m)^(> )+", "");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    private static String input(String... commands) {
        return String.join(lineSeparator(), commands) + lineSeparator() + "quit" + lineSeparator();
    }

    private static String output(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }
}
