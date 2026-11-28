package com.groth.android.videotoserver.connection.ssh;

import java.util.Locale;

public class ServerCommand {

    public static ServerCommand EMPTY = new ServerCommand("",false);
    private String command;
    private Boolean withGui;
    private Object[] parameters;

    public ServerCommand(String command, Boolean withGui) {
        this.command = command;
        this.withGui = withGui;
    }

    public ServerCommand(String command, Boolean withGui, Object... params) {
        this.command = command;
        this.withGui = withGui;
        parameters = params;
    }

    public Boolean getWithGui() {
        return withGui;
    }

    public void setWithGui(Boolean withGui) {
        this.withGui = withGui;
    }

    public String getCommand() {
        if (parameters != null)
        {
            // Remote commands are shell input, not user-facing text. Use a fixed locale so
            // floating-point arguments always use '.' regardless of the device locale.
            return String.format(Locale.ROOT, command, parameters);
        }
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setCommand(String command, Object... parameters) {
        this.command = command;
        this.parameters = parameters;
    }
}
