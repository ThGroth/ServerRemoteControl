package com.groth.android.videotoserver.connection.ssh;

public interface SSHServerYdoToolCommands {
    /**
     * This requieres the application ydotool to be installed. (Needs to be compiled manually
     * and to be copied to /usr/local/bin/ydotool (same to ydotoold)
     * <p>
     * To be able to run as sudo without password the sudoers file needs to be modified via visudo
     * thorsten ALL=(ALL:ALL) NOPASSWD: /usr/local/bin/ydotool
     */
    ServerCommand MOUSE_CLICK_LEFT = new ServerCommand("sudo ydotool click 0xC0", true);
    ServerCommand MOUSE_CLICK_RIGHT = new ServerCommand("sudo ydotool click 0xC1", true);
    ServerCommand MOUSE_CLICK_MIDDLE = new ServerCommand("sudo ydotool click 0xC2", true);

    default ServerCommand MOUSE_MOVE_RELATIVE(double dx, double dy) {
        return new ServerCommand("sudo ydotool mousemove -x %f -y %f", true, dx, dy);
    }

    default ServerCommand SEND_TEXT(String text) {
        return new ServerCommand("sudo ydotool type %s", true, ShellQuoting.quote(text));
    }


}
