package com.github.somprasongd.jthaismartcard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class TerminalListingTest {

    @Test
    void readersWithACardComeFirstAndKeepTheirOrder() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(
                FakeTerminals.emptyReader("A"),
                FakeCard.current().inReader("B"),
                FakeCard.current().inReader("C"),
                FakeTerminals.emptyReader("D")));

        assertEquals(Arrays.asList("B", "C", "A", "D"), reader.getTerminalNames());
    }

    @Test
    void theFirstReaderWithACardIsTheFirstInSystemOrder() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(
                FakeTerminals.emptyReader("A"),
                FakeCard.current().inReader("B"),
                FakeCard.current().inReader("C")));

        assertEquals("B", reader.getFirstTerminalNameWithCard());
    }

    @Test
    void noReaderHoldsACardGivesNullNotTheNameOfAnEmptyReader() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(
                FakeTerminals.emptyReader("A"), FakeTerminals.emptyReader("B")));

        assertNull(reader.getFirstTerminalNameWithCard());
        assertEquals(Arrays.asList("A", "B"), reader.getTerminalNames());
    }

    @Test
    void aBrokenReaderDoesNotHideTheOthers() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(
                FakeTerminals.brokenReader("Broken"), FakeCard.current().inReader("Good")));

        assertEquals(Arrays.asList("Good", "Broken"), reader.getTerminalNames());
        assertEquals("Good", reader.getFirstTerminalNameWithCard());
    }

    @Test
    void noReadersGivesAnEmptyList() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals());

        assertEquals(0, reader.getTerminalNames().size());
        assertNull(reader.getFirstTerminalNameWithCard());
    }
}
