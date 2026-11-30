package com.groth.android.videotoserver.buttonBar;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SendCommandBarCommandStateTest {

    @Test
    public void commandNames_areInIdOrder() {
        assertArrayEquals(
                new String[]{"Gui-Command", "Command", "Url", "Text"},
                SendCommandBar.CommandButtonState.getCommandNames());
    }

    @Test
    public void commandIds_mapToTheExpectedState() {
        assertEquals("Gui-Command", SendCommandBar.CommandButtonState.getById(0).getName());
        assertEquals("Command", SendCommandBar.CommandButtonState.getById(1).getName());
        assertEquals("Url", SendCommandBar.CommandButtonState.getById(2).getName());
        assertEquals("Text", SendCommandBar.CommandButtonState.getById(3).getName());
    }
}
