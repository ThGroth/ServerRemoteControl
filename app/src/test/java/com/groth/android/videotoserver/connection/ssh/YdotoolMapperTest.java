package com.groth.android.videotoserver.connection.ssh;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YdotoolMapperTest {

    @Test
    public void swapsGermanYAndZ() {
        assertEquals("yyy", YdotoolMapper.toYdotoolUsLayout("zzz"));
        assertEquals("zzz", YdotoolMapper.toYdotoolUsLayout("yyy"));
        assertEquals("YyZz", YdotoolMapper.toYdotoolUsLayout("ZzYy"));
    }

    @Test
    public void mapsGermanUmlautsAndSharpS() {
        assertEquals("';[-", YdotoolMapper.toYdotoolUsLayout("äöüß"));
        assertEquals("\":{-", YdotoolMapper.toYdotoolUsLayout("ÄÖÜß"));
    }

    @Test
    public void mapsShiftedGermanPunctuation() {
        assertEquals("/?&><_)*(^]}", YdotoolMapper.toYdotoolUsLayout("-_/:;?=()&+*"));
    }

    @Test
    public void mapsGermanQuoteSectionSignAndApostrophe() {
        assertEquals("@#|\\", YdotoolMapper.toYdotoolUsLayout("\"§'#"));
    }

    @Test
    public void leavesUnaffectedAsciiLettersAndDigitsUntouched() {
        assertEquals("abcABC123", YdotoolMapper.toYdotoolUsLayout("abcABC123"));
    }

    @Test
    public void mapsACompleteGermanSentence() {
        assertEquals("Hallo y'me", YdotoolMapper.toYdotoolUsLayout("Hallo zäme"));
    }

    @Test
    public void nullInputBecomesEmptyString() {
        assertEquals("", YdotoolMapper.toYdotoolUsLayout(null));
    }

    @Test
    public void safeGermanTextCanBeMappedCompletely() {
        assertTrue(YdotoolMapper.canMapAll("Hallo zäme, wie geht's?"));
        assertTrue(YdotoolMapper.canMapAll("abc ABC 123 !$%,."));
    }

    @Test
    public void altGrCharactersAreNotDirectlyMappable() {
        assertFalse(YdotoolMapper.canMapAll("test@example.com"));
        assertFalse(YdotoolMapper.canMapAll("{}[]\\|~^<>"));
        assertFalse(YdotoolMapper.canMapAll("€µ²³"));
    }
}
