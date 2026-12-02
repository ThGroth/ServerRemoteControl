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
    // ydotool click bit masks: 0x40 = button down, 0x80 = button up, 0x00 = left button.
    ServerCommand MOUSE_LEFT_DOWN = new ServerCommand("sudo ydotool click 0x40", true);
    ServerCommand MOUSE_LEFT_UP = new ServerCommand("sudo ydotool click 0x80", true);

    default ServerCommand MOUSE_MOVE_RELATIVE(double dx, double dy) {
        return new ServerCommand("sudo ydotool mousemove -x %f -y %f", true, dx, dy);
    }

    private static String buildYdotoolTextWithAt(String text) {
        StringBuilder command = new StringBuilder();
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) != '@') {
                continue;
            }
            appendYdotoolType(command, text.substring(start, i));
            appendYdotoolCommand(command, "sudo ydotool key 100:1 16:1 16:0 100:0");
            start = i + 1;
        }
        appendYdotoolType(command, text.substring(start));
        return command.toString();
    }

    private static void appendYdotoolType(StringBuilder command, String chunk) {
        if (chunk.isEmpty()) {
            return;
        }
        appendYdotoolCommand(command,
                "sudo ydotool type " + ShellQuoting.quote(
                        YdotoolMapper.toYdotoolUsLayout(chunk)));
    }

    private static void appendYdotoolCommand(StringBuilder command, String commandPart) {
        if (command.length() > 0) {
            command.append("; ");
        }
        command.append(commandPart);
    }

    default ServerCommand SEND_TEXT(String text) {
        // ydotool type injects US-layout keycodes. For German QWERTZ text, map the
        // characters to the key positions ydotool expects. AltGr-only characters
        // cannot be expressed this way, so use wtype for those when available.
        String value = text == null ? "" : text;
        String mappedText = YdotoolMapper.toYdotoolUsLayout(value);
        if (YdotoolMapper.canMapAll(value)) {
            return new ServerCommand("sudo ydotool type %s", false,
                    ShellQuoting.quote(mappedText));
        }

        // @ is common in addresses and is AltGr+Q on German QWERTZ. Mix normal
        // ydotool type chunks with explicit AltGr+Q key events instead of using wtype.
        if (value.indexOf('@') >= 0
                && YdotoolMapper.canMapAll(value.replace("@", ""))) {
            return new ServerCommand(buildYdotoolTextWithAt(value), false);
        }

        String quoted = ShellQuoting.quote(value);
        String quotedForYdotool = ShellQuoting.quote(mappedText);
        return new ServerCommand(
                "text=%s; mapped=%s;"
                        + " XDG_RUNTIME_DIR=\"${XDG_RUNTIME_DIR:-/run/user/$(id -u)}\";"
                        + " if [ -z \"$WAYLAND_DISPLAY\" ]; then"
                        + " for socket in \"$XDG_RUNTIME_DIR\"/wayland-*; do"
                        + " [ -S \"$socket\" ] && WAYLAND_DISPLAY=${socket##*/} && break; done;"
                        + " fi; export XDG_RUNTIME_DIR WAYLAND_DISPLAY;"
                        + " command -v wtype >/dev/null 2>&1"
                        + " && wtype \"$text\" || sudo ydotool type \"$mapped\"",
                false, quoted, quotedForYdotool);
    }


}
