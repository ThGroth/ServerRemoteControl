package com.groth.android.videotoserver.connection.ssh;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Locale;

public class ServerCommandTest {

    @Test
    public void emptyCommand_isEmptyAndNotGui() {
        assertEquals("", ServerCommand.EMPTY.getCommand());
        assertFalse(ServerCommand.EMPTY.getWithGui());
    }

    @Test
    public void constructorWithoutParameters_returnsCommandLiterally() {
        ServerCommand command = new ServerCommand("echo hello", false);

        assertEquals("echo hello", command.getCommand());
        assertFalse(command.getWithGui());
    }

    @Test
    public void constructorWithParameters_formatsCommand() {
        ServerCommand command = new ServerCommand("echo %s %d", true, "hello", 42);

        assertEquals("echo hello 42", command.getCommand());
        assertTrue(command.getWithGui());
    }

    @Test
    public void setCommandWithParameters_replacesFormatAndArguments() {
        ServerCommand command = new ServerCommand("old %s", false, "value");

        command.setCommand("new %s", "replacement");

        assertEquals("new replacement", command.getCommand());
    }

    @Test
    public void setCommandWithoutParameters_returnsNewPlainCommand() {
        ServerCommand command = new ServerCommand("old %s", false, "value");

        command.setCommand("plain command");

        assertEquals("plain command", command.getCommand());
    }

    @Test
    public void floatingPointArguments_useDotRegardlessOfDefaultLocale() {
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);

            ServerCommand command = new ServerCommand("%f %f", true, 12.5, -3.25);

            assertEquals("12.500000 -3.250000", command.getCommand());
        } finally {
            Locale.setDefault(originalLocale);
        }
    }

    @Test
    public void setWithGui_updatesFlag() {
        ServerCommand command = new ServerCommand("firefox", false);

        command.setWithGui(true);

        assertTrue(command.getWithGui());
    }
}
