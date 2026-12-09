package com.github.somprasongd.jthaismartcard.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

class ThaiDateTest {

    @Test
    void parsesAndFormatsACompleteDate() {
        ThaiDate d = ThaiDate.parse("25400115");
        assertEquals(2540, d.getBuddhistYear());
        assertEquals(1997, d.getGregorianYear());
        assertEquals(1, d.getMonth());
        assertEquals(15, d.getDay());
        assertTrue(d.isComplete());
        assertEquals(LocalDate.of(1997, 1, 15), d.toLocalDate());
        assertEquals("15 มกราคม 2540", d.format(ThaiDate.Style.FULL));
        assertEquals("15 ม.ค. 2540", d.format(ThaiDate.Style.MEDIUM));
        assertEquals("25400115", d.toString());
    }

    @Test
    void formatsEveryMonth() {
        String[] full = {"มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
            "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"};
        String[] shortNames = {"ม.ค.", "ก.พ.", "มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.",
            "ก.ค.", "ส.ค.", "ก.ย.", "ต.ค.", "พ.ย.", "ธ.ค."};
        for (int m = 1; m <= 12; m++) {
            ThaiDate d = ThaiDate.parse(String.format("2560%02d01", m));
            assertEquals("1 " + full[m - 1] + " 2560", d.format(ThaiDate.Style.FULL));
            assertEquals("1 " + shortNames[m - 1] + " 2560", d.format(ThaiDate.Style.MEDIUM));
        }
    }

    /** The 1.x code parsed month-only dates as Gregorian but formatted them as Buddhist: +543 years. */
    @Test
    void aMonthOnlyDateKeepsItsYear() {
        ThaiDate d = ThaiDate.parse("25400100");
        assertEquals("มกราคม 2540", d.format(ThaiDate.Style.FULL));
        assertEquals("ม.ค. 2540", d.format(ThaiDate.Style.MEDIUM));
        assertFalse(d.isComplete());
        assertNull(d.toLocalDate());
        assertEquals("25400100", d.toString());
    }

    @Test
    void aYearOnlyDateIsJustTheYear() {
        ThaiDate d = ThaiDate.parse("25400000");
        assertEquals("2540", d.format(ThaiDate.Style.FULL));
        assertEquals(0, d.getMonth());
        assertEquals(0, d.getDay());
    }

    @Test
    void theLifetimeExpiryDateIsNotARealDate() {
        ThaiDate d = ThaiDate.parse("99999999");
        assertTrue(d.isLifetime());
        assertFalse(d.isComplete());
        assertNull(d.toLocalDate());
        assertEquals("ตลอดชีพ", d.format(ThaiDate.Style.FULL));
        assertEquals("99999999", d.toString());
    }

    /** The 1.x parser was lenient: 30 February silently became 2 March, and month 13 became January next year. */
    @Test
    void rejectsDatesThatDoNotExist() {
        String[] invalid = {"25400230", "25400431", "25401301", "25400132", "25400015", "25410229", "00000101",
            "2540011", "254001155", "2540O115", "", "  ", "abcdefgh", "-5400115", "+5400115"};
        for (String text : invalid) {
            assertThrows(IllegalArgumentException.class, () -> ThaiDate.parse(text), "'" + text + "'");
            assertNull(ThaiDate.parseOrNull(text), "'" + text + "'");
            assertEquals("", ThaiDate.formatOrEmpty(text, ThaiDate.Style.FULL), "'" + text + "'");
        }
        assertThrows(IllegalArgumentException.class, () -> ThaiDate.parse(null));
        assertNull(ThaiDate.parseOrNull(null));
    }

    @Test
    void leapDaysFollowTheGregorianCalendar() {
        // 2543 BE = 2000 (leap), 2540 BE = 1997 (not leap)
        assertEquals("29 กุมภาพันธ์ 2543", ThaiDate.parse("25430229").format(ThaiDate.Style.FULL));
        assertThrows(IllegalArgumentException.class, () -> ThaiDate.parse("25400229"));
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertEquals("1 มกราคม 2560", ThaiDate.parse(" 25600101 ").format(ThaiDate.Style.FULL));
    }

    @Test
    void formattingDoesNotDependOnTheDefaultLocaleOrTimeZone() {
        Locale locale = Locale.getDefault();
        TimeZone zone = TimeZone.getDefault();
        try {
            for (Locale l : new Locale[]{Locale.US, Locale.forLanguageTag("th-TH"), Locale.GERMANY, Locale.JAPAN}) {
                Locale.setDefault(l);
                TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
                assertEquals("15 มกราคม 2540", ThaiDate.parse("25400115").format(ThaiDate.Style.FULL));
                TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Pago_Pago"));
                assertEquals("15 มกราคม 2540", ThaiDate.parse("25400115").format(ThaiDate.Style.FULL));
            }
        } finally {
            Locale.setDefault(locale);
            TimeZone.setDefault(zone);
        }
    }

    @Test
    void ageInYearsCountsBirthdays() {
        ThaiDate birth = ThaiDate.parse("25400115"); // 15 January 1997
        assertEquals(26, birth.ageYears(LocalDate.of(2024, 1, 14)));
        assertEquals(27, birth.ageYears(LocalDate.of(2024, 1, 15)));
        assertEquals(27, birth.ageYears(LocalDate.of(2024, 12, 31)));
        assertEquals(0, birth.ageYears(LocalDate.of(1997, 1, 15)));
    }

    /**
     * The 1.x month calculation ignored the day (it returned 2 below) and, when the months were equal
     * and the day not yet reached, returned the current month number instead of 11.
     */
    @Test
    void ageInMonthsIsTheMonthsSinceTheLastBirthday() {
        ThaiDate birth = ThaiDate.parse("25400115"); // 15 January 1997
        assertEquals(1, birth.ageMonths(LocalDate.of(2024, 3, 10)));  // 27 y 1 m 24 d
        assertEquals(2, birth.ageMonths(LocalDate.of(2024, 3, 15)));  // 27 y 2 m 0 d
        assertEquals(11, birth.ageMonths(LocalDate.of(2024, 1, 10))); // 26 y 11 m 26 d
        assertEquals(0, birth.ageMonths(LocalDate.of(2024, 1, 15)));  // 27 y 0 m 0 d
        assertEquals(0, birth.ageMonths(LocalDate.of(2024, 2, 14)));  // 27 y 0 m 30 d
        assertEquals(10, birth.ageMonths(LocalDate.of(2024, 12, 14))); // 27 y 10 m 29 d
    }

    @Test
    void ageNeverGoesNegativeAndNeverThrows() {
        ThaiDate future = ThaiDate.parse("25700101"); // 2027
        assertEquals(0, future.ageYears(LocalDate.of(2024, 1, 1)));
        assertEquals(0, future.ageMonths(LocalDate.of(2024, 1, 1)));
        assertEquals(0, ThaiDate.parse("99999999").ageYears(LocalDate.of(2024, 1, 1)));
    }

    @Test
    void anUnknownMonthCountsAsJanuaryAndAnUnknownDayAsTheFirst() {
        assertEquals(27, ThaiDate.parse("25400000").ageYears(LocalDate.of(2024, 1, 1)));
        assertEquals(26, ThaiDate.parse("25400000").ageYears(LocalDate.of(2023, 12, 31)));
        assertEquals(27, ThaiDate.parse("25400300").ageYears(LocalDate.of(2024, 3, 1)));
    }

    @Test
    void equalDatesAreEqual() {
        assertEquals(ThaiDate.parse("25400115"), ThaiDate.parse("25400115"));
        assertEquals(ThaiDate.parse("25400115").hashCode(), ThaiDate.parse("25400115").hashCode());
        assertFalse(ThaiDate.parse("25400115").equals(ThaiDate.parse("25400116")));
        assertEquals(ThaiDate.parse("99999999"), ThaiDate.parse("99999999"));
    }

    @Test
    void sourceFileIsCompiledAsUtf8() {
        assertEquals("ตลอดชีพ", ThaiDate.LIFETIME_TEXT);
        assertEquals("มกราคม 2540", ThaiDate.parse("25400100").format(ThaiDate.Style.FULL));
        assertEquals("ธันวาคม 2540", ThaiDate.parse("25401200").format(ThaiDate.Style.FULL));
        assertEquals("พฤษภาคม 2540", ThaiDate.parse("25400500").format(ThaiDate.Style.FULL));
        assertEquals("ม.ค. 2540", ThaiDate.parse("25400100").format(ThaiDate.Style.MEDIUM));
    }
}
