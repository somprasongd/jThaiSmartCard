package com.github.somprasongd.jthaismartcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class NameAndAddressTest {

    @Test
    void nullsBecomeEmptyStrings() {
        Name name = new Name(null, null, null, null);
        assertEquals("", name.getTitle());
        assertEquals("", name.toString());
        name.setMidName(null);
        assertEquals("", name.getMidName());

        Address address = new Address(null, null, null, null, null, null, null);
        assertEquals("", address.getHouseNo());
        address.setProvince(null);
        assertEquals("", address.getProvince());
        assertEquals("", address.toString());
    }

    @Test
    void aNameWithAMiddleNameHasSingleSpaces() {
        assertEquals("นายA B C", new Name("นาย", "A", "B", "C").toString());
        assertFalse(new Name("", "A", "", "C").toString().contains("  "));
    }

    @Test
    void valueObjectsCompareByContent() {
        assertEquals(new Name("a", "b", "c", "d"), new Name("a", "b", "c", "d"));
        assertEquals(new Name("a", "b", "c", "d").hashCode(), new Name("a", "b", "c", "d").hashCode());
        assertFalse(new Name("a", "b", "c", "d").equals(new Name("a", "b", "c", "e")));
        assertFalse(new Name("a", "b", "c", "d").equals(new Name("a", "b", "c", "d", true)));
        assertEquals(new Address("1", "2", "3", "4", "5", "6", "7"), new Address("1", "2", "3", "4", "5", "6", "7"));
        assertFalse(new Address("1", "2", "3", "4", "5", "6", "7").equals(new Address("1", "2", "3", "4", "5", "6", "8")));
    }
}
