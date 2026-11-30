package com.groth.android.videotoserver.connection.ssh;

/**
 * Quotes values that are interpolated into remote shell commands.
 * Single quotes protect all shell metacharacters; an embedded single quote is
 * represented as the usual shell sequence {@code '\''}.
 */
final class ShellQuoting {

    private ShellQuoting() {
    }

    static String quote(String value) {
        if (value == null) {
            return "''";
        }
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
