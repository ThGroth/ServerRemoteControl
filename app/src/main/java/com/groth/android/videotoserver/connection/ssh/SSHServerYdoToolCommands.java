package com.groth.android.videotoserver.connection.ssh;

public interface SSHServerYdoToolCommands {
    ServerCommand MOUSE_CLICK_LEFT = new ServerCommand("ydotool click 0xC0", true);
    ServerCommand MOUSE_CLICK_RIGHT = new ServerCommand("ydotool click 0xC1", true);
    ServerCommand MOUSE_CLICK_MIDDLE = new ServerCommand("ydotool click 0xC2", true);

    default ServerCommand MOUSE_MOVE_RELATIVE(double dx, double dy) {
        return new ServerCommand("ydotool mousemove -x %f -y %f", true, dx, dy);
    }

    default ServerCommand SEND_TEXT(String text) {
        return new ServerCommand("ydotool type '%s'", true, text);
    }


}
