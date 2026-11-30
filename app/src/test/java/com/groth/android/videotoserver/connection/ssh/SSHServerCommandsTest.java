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
    }

    @Test
    public void waylandMouseMove_formatsFloatingPointArguments() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool mousemove -x 12.500000 -y -3.250000", true,
                commands.MOUSE_MOVE_RELATIVE(12.5, -3.25));
    }

    @Test
    public void waylandSendText_buildsYdotoolTypeCommand() {
        SSHServerYdoToolCommands commands = new SSHServerYdoToolCommands() {
        };

        assertCommand("sudo ydotool type 'hello world'", true, commands.SEND_TEXT("hello world"));
    }

    @Test
    public void xorgSendUrl_buildsQuotedFirefoxCommand() {
        SSHServerXorgCommands commands = new SSHServerXorgCommands() {
        };

        assertCommand("firefox 'https://example.com'", true,
                commands.SEND_URL("https://example.com"));
    }
}
