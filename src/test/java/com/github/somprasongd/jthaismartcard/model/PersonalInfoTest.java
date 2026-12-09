package com.github.somprasongd.jthaismartcard.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PersonalInfoTest {

    @Test
    void anEmptyObjectNeverThrows() {
        PersonalInfo p = new PersonalInfo();
        assertEquals("", p.getSexDesc());
        assertEquals("", p.getFormattedBod());
        assertEquals("", p.getFormattedDateOfIssue());
        assertEquals("", p.getFormattedDateOfExpiry());
        assertEquals(0, p.getAgeYear());
        assertEquals(0, p.getAgeMonth());
        assertNull(p.getBirthDate());
        assertNull(p.getFacesImage());
        assertEquals(" ", p.toString());
        assertEquals(PersonalInfo.CARD_UNKNOWN, p.getCardType());
    }

    @Test
    void toStringSurvivesAnEmptyName() {
        PersonalInfo p = new PersonalInfo();
        p.setThaiName(new Name());
        p.setPid("1");
        assertEquals(" 1", p.toString());
    }

    @Test
    void sexDescriptionIsThai() {
        PersonalInfo p = new PersonalInfo();
        p.setSex("1");
        assertEquals("ชาย", p.getSexDesc());
        p.setSex("2");
        assertEquals("หญิง", p.getSexDesc());
        p.setSex("3");
        assertEquals("", p.getSexDesc());
    }

    /** The 1.x formatted getters threw (or returned garbage) for dates the card stores as partial or invalid. */
    @Test
    void formattedDatesNeverThrow() {
        PersonalInfo p = new PersonalInfo();
        p.setBod("25400100");
        p.setDateOfIssue("garbage");
        p.setDateOfExpiry("99999999");
        assertEquals("มกราคม 2540", p.getFormattedBod());
        assertEquals("", p.getFormattedDateOfIssue());
        assertEquals("ตลอดชีพ", p.getFormattedDateOfExpiry());
        assertNull(p.getIssueDate());
    }

    @Test
    void ageIsComputedFromTheBirthDate() {
        PersonalInfo p = new PersonalInfo();
        p.setBod("25400115");
        assertEquals(27, p.getAgeYear(LocalDate.of(2024, 3, 10)));
        assertEquals(1, p.getAgeMonth(LocalDate.of(2024, 3, 10)));
        // the no-argument forms use today's date and must at least be consistent
        assertEquals(p.getAgeYear(LocalDate.now()), p.getAgeYear());
    }

    @Test
    void aBirthDateInTheFutureOrInvalidGivesAgeZeroWithoutThrowing() {
        PersonalInfo p = new PersonalInfo();
        p.setBod("99990101");
        assertEquals(0, p.getAgeYear());
        p.setBod("not a date");
        assertEquals(0, p.getAgeYear());
        assertEquals(0, p.getAgeMonth());
    }

    @Test
    void thePhotoIsCopiedSoCallersCannotChangeIt() {
        byte[] original = {1, 2, 3};
        PersonalInfo p = new PersonalInfo();
        p.setFacesImage(original);
        original[0] = 9;
        byte[] first = p.getFacesImage();
        first[1] = 9;
        assertArrayEquals(new byte[]{1, 2, 3}, p.getFacesImage());
        assertNotSame(p.getFacesImage(), p.getFacesImage());
    }

    @Test
    void cardTypeConstantsAreStatic() throws NoSuchFieldException {
        assertEquals(24, PersonalInfo.CARD_ST_DP66_B);
        assertEquals(26, PersonalInfo.CARD_JCOP_31);
        assertEquals(20, PersonalInfo.CARD_UNKNOWN);
        for (String name : new String[]{"CARD_UNKNOWN", "CARD_ST_DP66_B", "CARD_JCOP_31"}) {
            int modifiers = PersonalInfo.class.getField(name).getModifiers();
            assertTrue(Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers), name);
        }
    }
}
