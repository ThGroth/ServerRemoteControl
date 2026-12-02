package com.groth.android.videotoserver.connection.ssh;

import java.util.Map;

/**
 * Translates text typed for a German QWERTZ layout into the characters that
 * {@code ydotool type} expects when its internal keymap is US QWERTY.
 *
 * <p>The mapping is based on the physical key positions of the German basic
 * layout. It covers letters, umlauts, shifted punctuation and the other
 * first/second-level characters. Characters that require AltGr on the German
 * layout cannot be expressed through {@code ydotool type} and are left
 * unchanged. {@code @} is handled separately as an explicit AltGr+Q key event;
 * the remaining AltGr characters should use {@code wtype}.</p>
 */
public final class YdotoolMapper {

    private static final Map<Character, String> DE_TO_US = Map.ofEntries(
            // Letters whose physical positions differ
            Map.entry('y', "z"), Map.entry('Y', "Z"),
            Map.entry('z', "y"), Map.entry('Z', "Y"),

            // Right-hand punctuation / number row
            Map.entry('-', "/"), Map.entry('_', "?"),
            Map.entry('/', "&"), Map.entry(':', ">"),
            Map.entry(';', "<"), Map.entry('?', "_"),
            Map.entry('=', ")"), Map.entry('(', "*"),
            Map.entry(')', "("), Map.entry('&', "^"),
            Map.entry('+', "]"), Map.entry('*', "}"),
            Map.entry('"', "@"), Map.entry('§', "#"),
            Map.entry('\'', "|"), Map.entry('#', "\\"),
            Map.entry('°', "~"),

            // German-specific letters
            Map.entry('ä', "'"), Map.entry('Ä', "\""),
            Map.entry('ö', ";"), Map.entry('Ö', ":"),
            Map.entry('ü', "["), Map.entry('Ü', "{"),
            Map.entry('ß', "-")
    );

    private YdotoolMapper() {
    }

    public static String toYdotoolUsLayout(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder result = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char character = input.charAt(i);
            String mapped = DE_TO_US.get(character);
            result.append(mapped == null ? String.valueOf(character) : mapped);
        }
        return result.toString();
    }

    /**
     * Returns whether every character can be produced by {@code ydotool type}
     * through this mapping. AltGr-only characters (for example {@code @},
     * brackets and backslash) return {@code false}; those need {@code wtype} or
     * another input backend.
     */
    public static boolean canMapAll(String input) {
        if (input == null) {
            return true;
        }
        for (int i = 0; i < input.length(); i++) {
            char character = input.charAt(i);
            if (DE_TO_US.containsKey(character) || isSafeUnmapped(character)) {
                continue;
            }
            return false;
        }
        return true;
    }

    private static boolean isSafeUnmapped(char character) {
        if ((character >= 'a' && character <= 'z')
                || (character >= 'A' && character <= 'Z')
                || (character >= '0' && character <= '9')) {
            return true;
        }
        return character == ' '
                || character == '!'
                || character == '$'
                || character == '%'
                || character == ','
                || character == '.';
    }
}
