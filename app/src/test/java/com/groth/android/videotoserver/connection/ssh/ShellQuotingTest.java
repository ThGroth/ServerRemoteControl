package com.groth.android.videotoserver.connection.ssh;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ShellQuotingTest {

    @Test
    public void simpleValue_isWrappedInSingleQuotes() {
        assertEquals("'hello world'", ShellQuoting.quote("hello world"));
    }

    @Test
    public void shellMetacharacters_remainLiteralInsideSingleQuotes() {
        assertEquals("'$HOME; rm -rf /'", ShellQuoting.quote("$HOME; rm -rf /"));
    }

    @Test
    public void embeddedSingleQuote_isEscapedForShell() {
        assertEquals("'it'\\''s'", ShellQuoting.quote("it's"));
    }

    @Test
    public void nullValue_becomesEmptyQuotedString() {
        assertEquals("''", ShellQuoting.quote(null));
    }
}
