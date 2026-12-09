package com.github.somprasongd.jthaismartcard.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.somprasongd.jthaismartcard.model.Name;
import org.junit.jupiter.api.Test;

class NameParserTest {

    @Test
    void parsesAThaiNameWithoutAMiddleName() {
        Name name = NameParser.parseThai("นาย#สมชาย##ใจดี");
        assertEquals("นาย", name.getTitle());
        assertEquals("สมชาย", name.getFirstName());
        assertEquals("", name.getMidName());
        assertEquals("ใจดี", name.getLastName());
        assertEquals("นายสมชาย ใจดี", name.toString());
    }

    @Test
    void parsesAThaiNameWithAMiddleName() {
        Name name = NameParser.parseThai("นางสาว#สมหญิง#แก้ว#ใจดี");
        assertEquals("แก้ว", name.getMidName());
        assertEquals("นางสาวสมหญิง แก้ว ใจดี", name.toString());
    }

    @Test
    void keepsTrailingEmptyPartsInsteadOfDroppingTheWholeName() {
        // "split(#)" without a limit drops trailing empty parts; the 1.x code then lost the whole name
        Name name = NameParser.parseThai("นาย#สมชาย##");
        assertEquals("นาย", name.getTitle());
        assertEquals("สมชาย", name.getFirstName());
        assertEquals("", name.getLastName());
        assertEquals("นายสมชาย", name.toString());
    }

    @Test
    void parsesAnEnglishNameWithSpacesAfterTheTitle() {
        Name name = NameParser.parseEnglish("Mr.#Somchai##Jaidee");
        assertTrue(name.isLatin());
        assertEquals("Mr. Somchai Jaidee", name.toString());
    }

    @Test
    void anEnglishNameWithoutATitleHasNoLeadingSpace() {
        assertEquals("Somchai Jaidee", NameParser.parseEnglish("#Somchai##Jaidee").toString());
    }

    @Test
    void toleratesFewerOrMoreParts() {
        assertEquals("สมชาย", NameParser.parseThai("สมชาย").getFirstName());
        assertEquals("นาย", NameParser.parseThai("นาย#สมชาย").getTitle());
        Name three = NameParser.parseThai("นาย#สมชาย#ใจดี");
        assertEquals("ใจดี", three.getLastName());
        assertEquals("", three.getMidName());
        Name five = NameParser.parseThai("นาย#สมชาย#ก#ใจ#ดี");
        assertEquals("ใจ ดี", five.getLastName());
    }

    @Test
    void emptyAndNullGiveAnEmptyNameThatNeverThrows() {
        for (String raw : new String[]{null, "", "   ", "\0\0"}) {
            Name name = NameParser.parseThai(raw);
            assertEquals("", name.getFirstName());
            assertEquals("", name.toString());
            assertFalse(name.toString().contains("null"));
        }
    }

    @Test
    void stripsCardPaddingAroundParts() {
        Name name = NameParser.parseThai("นาย #สมชาย # #ใจดี  \0\0\0");
        assertEquals("นาย", name.getTitle());
        assertEquals("", name.getMidName());
        assertEquals("ใจดี", name.getLastName());
    }
}
