package com.groth.android.videotoserver.connection.ssh;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SSHServerCommandsTest {

    @Test
    public void linuxCommands_haveExpectedTextAndGuiFlags() {
        assertCommand("filmab", false, SSHServerLinuxCommands.COMBI_MONITOR_START);
        assertCommand("filmaus", false, SSHServerLinuxCommands.COMBI_MONITOR_STOP);
        assertCommand("switchonoff WZSound on", false, SSHServerLinuxCommands.WZ_SOUND_ON);
        assertCommand("switchonoff WZSound off", false, SSHServerLinuxCommands.WZ_SOUND_OFF);
        assertCommand("systemctl --user restart pulseaudio.service", false,
                SSHServerLinuxCommands.RESTART_PULSE);
    }

    private static void assertCommand(String expectedText, boolean expectedWithGui,
                                      ServerCommand command) {
        assertEquals(expectedText, command.getCommand());
        if (expectedWithGui) {
            assertTrue(command.getWithGui());
        } else {
            assertFalse(command.getWithGui());
        }
    }

    @Test
    public void linuxSendUrl_buildsQuotedFirefoxCommand() {
        SSHServerLinuxCommands commands = new SSHServerLinuxCommands() {
        };

        assertCommand("firefox 'https://example.com'", true,
                commands.SEND_URL("https://example.com"));
    }

    @Test
    public void xorgMouseMove_formatsFloatingPointArguments() {
        SSHServerXorgCommands commands = new SSHServerXorgCommands() {
        };

        assertCommand("xdotool mousemove_relative -- 12.500000 -3.250000", true,
                commands.MOUSE_MOVE_RELATIVE(12.5, -3.25));
    }

    @Test
    public void xorgSendText_buildsXdotoolTypeCommand() {
        SSHServerXorgCommands commands = new SSHServerXorgCommands() {
        };

        assertCommand("xdotool type 'hello world'", true, commands.SEND_TEXT("hello world"));
    }

    @Test
    public void xorgMouseClicks_haveExpectedButtonsAndGuiFlags() {
        assertCommand("xdotool click 1", true, SSHServerXorgCommands.MOUSE_CLICK_LEFT);
        assertCommand("xdotool click 3", true, SSHServerXorgCommands.MOUSE_CLICK_RIGHT);
        assertCommand("xdotool click 2", true, SSHServerXorgCommands.MOUSE_CLICK_MIDDLE);
        assertCommand("xdotool mousedown 1", true, SSHServerXorgCommands.MOUSE_LEFT_DOWN);
        assertCommand("xdotool mouseup 1", true, SSHServerXorgCommands.MOUSE_LEFT_UP);
    }

    @Test
    public void xorgSendText_escapesEmbeddedSingleQuotes() {
        SSHServerXorgCommands commands = new SSHServerXorgCommands() {
        };

        assertCommand("xdotool type 'it'\\''s'", true, commands.SEND_TEXT("it's"));
    }

    @Test
    public void waylandMouseClicks_haveExpectedButtonsAndGuiFlags() {
        assertCommand("sudo ydotool click 0xC0", true, SSHServerYdoToolCommands.MOUSE_CLICK_LEFT);
        assertCommand("sudo ydotool click 0xC1", true, SSHServerYdoToolCommands.MOUSE_CLICK_RIGHT);
        assertCommand("sudo ydotool click 0xC2", true, SSHServerYdoToolCommands.MOUSE_CLICK_MIDDLE);
        assertCommand("sudo ydotool click 0x40", true, SSHServerYdoToolCommands.MOUSE_LEFT_DOWN);
        assertCommand("sudo ydotool click 0x80", true, SSHServerYdoToolCommands.MOUSE_LEFT_UP);
    }

    @Test
    public void waylandMouseMove_formatsFloatingPointArguments() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool mousemove -x 12.500000 -y -3.250000", true,
                commands.MOUSE_MOVE_RELATIVE(12.5, -3.25));
    }

    @Test
    public void waylandSendText_mapsSafeTextDirectlyForYdotool() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool type 'hello world'", false,
                commands.SEND_TEXT("hello world"));
    }

    @Test
    public void waylandSendText_mapsGermanLayoutForYdotool() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool type 'yyy'", false, commands.SEND_TEXT("zzz"));
    }

    @Test
    public void waylandSendText_mapsEmbeddedSingleQuotes() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool type 'it|s'", false, commands.SEND_TEXT("it's"));
    }

    @Test
    public void waylandSendText_typesAtWithAltGrQ() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand(
                "sudo ydotool type 'test';"
                        + " sudo ydotool key 100:1 16:1 16:0 100:0;"
                        + " sudo ydotool type 'example.com'",
                false,
                commands.SEND_TEXT("test@example.com"));
    }

    @Test
    public void waylandSendText_mapsGermanTextAroundAt() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand(
                "sudo ydotool type 'y';"
                        + " sudo ydotool key 100:1 16:1 16:0 100:0;"
                        + " sudo ydotool type 'y'",
                false,
                commands.SEND_TEXT("z@z"));
    }

    @Test
    public void waylandSendText_typesLeadingAtWithoutEmptyTypeCommand() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand(
                "sudo ydotool key 100:1 16:1 16:0 100:0;"
                        + " sudo ydotool type 'example.com'",
                false,
                commands.SEND_TEXT("@example.com"));
    }

    @Test
    public void waylandSendText_usesWtypeForOtherAltGrCharacters() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand(
                "text='test€example'; mapped='test€example';"
                        + " XDG_RUNTIME_DIR=\"${XDG_RUNTIME_DIR:-/run/user/$(id -u)}\";"
                        + " if [ -z \"$WAYLAND_DISPLAY\" ]; then"
                        + " for socket in \"$XDG_RUNTIME_DIR\"/wayland-*; do"
                        + " [ -S \"$socket\" ] && WAYLAND_DISPLAY=${socket##*/} && break; done;"
                        + " fi; export XDG_RUNTIME_DIR WAYLAND_DISPLAY;"
                        + " command -v wtype >/dev/null 2>&1"
                        + " && wtype \"$text\" || sudo ydotool type \"$mapped\"",
                false,
                commands.SEND_TEXT("test€example"));
    }

    @Test
    public void xorgSendUrl_buildsQuotedFirefoxCommand() {
        SSHServerXorgCommands commands = new SSHServerXorgCommands() {
        };

        assertCommand("firefox 'https://example.com'", true,
                commands.SEND_URL("https://example.com"));
    }
}
