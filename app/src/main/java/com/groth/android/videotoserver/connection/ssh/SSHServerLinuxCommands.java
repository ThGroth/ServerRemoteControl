package com.groth.android.videotoserver.connection.ssh;

public interface SSHServerLinuxCommands {
    ServerCommand COMBI_MONITOR_START = new ServerCommand("filmab", false);
    ServerCommand COMBI_MONITOR_STOP = new ServerCommand("filmaus", false);
    ServerCommand WZ_SOUND_ON = new ServerCommand("switchonoff WZSound on", false);
    ServerCommand WZ_SOUND_OFF = new ServerCommand("switchonoff WZSound off", false);
    ServerCommand RESTART_PULSE = new ServerCommand(
            "systemctl --user restart pulseaudio.service", false);

    default ServerCommand SEND_URL(String url) {
        return new ServerCommand("firefox %s", true, ShellQuoting.quote(url));
    }


}
