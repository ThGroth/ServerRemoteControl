package com.groth.android.videotoserver.connection.ssh;

public interface SSHServerXorgCommands {
    ServerCommand MOUSE_CLICK_LEFT = new ServerCommand("xdotool click 1",true);
    ServerCommand MOUSE_CLICK_RIGHT = new ServerCommand("xdotool click 3", true);
    ServerCommand MOUSE_CLICK_MIDDLE = new ServerCommand("xdotool click 2", true);
    ServerCommand MOUSE_LEFT_DOWN = new ServerCommand("xdotool mousedown 1", true);
    ServerCommand MOUSE_LEFT_UP = new ServerCommand("xdotool mouseup 1", true);
    ServerCommand COMBI_MONITOR_START =  new ServerCommand("filmab",false);
    ServerCommand COMBI_MONITOR_STOP =  new ServerCommand("filmaus",false);
    ServerCommand WZ_SOUND_ON = new ServerCommand("switchonoff WZSound on", false);
    ServerCommand WZ_SOUND_OFF = new ServerCommand("switchonoff WZSound off", false);
    ServerCommand RESTART_PULSE = new ServerCommand(
            "systemctl --user restart pulseaudio.service", false);

    default ServerCommand MOUSE_MOVE_RELATIVE(double dx,double dy)
    {
        return new ServerCommand("xdotool mousemove_relative -- %f %f", true, dx, dy);
    }

    default ServerCommand SEND_URL(String url) {
        return new ServerCommand("firefox %s", true, ShellQuoting.quote(url));
    }

    default ServerCommand SEND_TEXT(String text) {
        return new ServerCommand("xdotool type %s", true, ShellQuoting.quote(text));
    }


}
