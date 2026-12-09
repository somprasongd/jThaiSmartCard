package com.github.somprasongd.jthaismartcard.format;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;

/**
 * A date as stored on the Thai ID card: {@code yyyyMMdd} in the Buddhist Era.
 *
 * <p>The card also uses partial dates: {@code 25400100} means "January 2540, day unknown",
 * {@code 25400000} means "2540, month and day unknown", and {@code 99999999} is the
 * expiry date of a lifetime card. All of these are represented, and none is ever
 * silently turned into a different date.</p>
 *
 * <p>Formatting does not use {@code Locale}-dependent calendars, so the result is the same on
 * every JDK: the year is always the Buddhist Era year.</p>
 */
public final class ThaiDate {

    /**
     * How a date is written.
     */
    public enum Style {
        /** {@code 15 มกราคม 2540}. */
        FULL,
        /** {@code 15 ม.ค. 2540}. */
        MEDIUM
    }

    /** Text used for the expiry date of a lifetime card. */
    public static final String LIFETIME_TEXT = "ตลอดชีพ";

    private static final String LIFETIME_RAW = "99999999";
    private static final int BUDDHIST_OFFSET = 543;

    private static final String[] MONTHS_FULL = {
        "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
        "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"};
    private static final String[] MONTHS_SHORT = {
        "ม.ค.", "ก.พ.", "มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.",
        "ก.ค.", "ส.ค.", "ก.ย.", "ต.ค.", "พ.ย.", "ธ.ค."};

    private final int buddhistYear;
    private final int month;
    private final int day;
    private final boolean lifetime;

    private ThaiDate(int buddhistYear, int month, int day, boolean lifetime) {
        this.buddhistYear = buddhistYear;
        this.month = month;
        this.day = day;
        this.lifetime = lifetime;
    }

    /**
     * Parses a card date.
     *
     * @param yyyyMMdd eight digits, Buddhist Era; surrounding whitespace is ignored
     * @return the date
     * @throws IllegalArgumentException if the text is not a valid card date (wrong length,
     *                                  non-digits, month 13, 30 February, a day without a month, ...)
     */
    public static ThaiDate parse(String yyyyMMdd) {
        if (yyyyMMdd == null) {
            throw new IllegalArgumentException("date is null");
        }
        String s = yyyyMMdd.trim();
        if (s.length() != 8) {
            throw new IllegalArgumentException("date must have 8 digits: '" + s + "'");
        }
        for (int i = 0; i < 8; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("date must be digits only: '" + s + "'");
            }
        }
        if (s.equals(LIFETIME_RAW)) {
            return new ThaiDate(9999, 0, 0, true);
        }
        int year = Integer.parseInt(s.substring(0, 4));
        int month = Integer.parseInt(s.substring(4, 6));
        int day = Integer.parseInt(s.substring(6, 8));
        if (year < 1) {
            throw new IllegalArgumentException("invalid year: '" + s + "'");
        }
        if (month > 12) {
            throw new IllegalArgumentException("invalid month: '" + s + "'");
        }
        if (month == 0 && day != 0) {
            throw new IllegalArgumentException("day without month: '" + s + "'");
        }
        if (day > 31) {
            throw new IllegalArgumentException("invalid day: '" + s + "'");
        }
        if (month != 0 && day != 0) {
            try {
                LocalDate.of(year - BUDDHIST_OFFSET, month, day);
            } catch (DateTimeException e) {
                throw new IllegalArgumentException("no such date: '" + s + "'", e);
            }
        }
        return new ThaiDate(year, month, day, false);
    }

    /**
     * Parses a card date, returning {@code null} instead of throwing.
     *
     * @param yyyyMMdd the text, may be {@code null}
     * @return the date, or {@code null} if the text is {@code null}, blank or not a valid card date
     */
    public static ThaiDate parseOrNull(String yyyyMMdd) {
        if (yyyyMMdd == null || yyyyMMdd.trim().isEmpty()) {
            return null;
        }
        try {
            return parse(yyyyMMdd);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Formats a card date; never throws.
     *
     * @param yyyyMMdd the card text, may be {@code null}
     * @param style    the style
     * @return the formatted date, or the empty string if the text is not a valid card date
     */
    public static String formatOrEmpty(String yyyyMMdd, Style style) {
        ThaiDate date = parseOrNull(yyyyMMdd);
        return date == null ? "" : date.format(style);
    }

    /**
     * @return the year in the Buddhist Era (for example 2540); 9999 for a lifetime date
     */
    public int getBuddhistYear() {
        return buddhistYear;
    }

    /**
     * @return the year in the Gregorian calendar (for example 1997)
     */
    public int getGregorianYear() {
        return buddhistYear - BUDDHIST_OFFSET;
    }

    /**
     * @return the month 1-12, or 0 if unknown
     */
    public int getMonth() {
        return month;
    }

    /**
     * @return the day of month 1-31, or 0 if unknown
     */
    public int getDay() {
        return day;
    }

    /**
     * @return {@code true} for the expiry date of a lifetime card ({@code 99999999})
     */
    public boolean isLifetime() {
        return lifetime;
    }

    /**
     * @return {@code true} if the year, month and day are all known
     */
    public boolean isComplete() {
        return !lifetime && month != 0 && day != 0;
    }

    /**
     * @return the Gregorian date, or {@code null} unless the date is complete
     */
    public LocalDate toLocalDate() {
        return isComplete() ? LocalDate.of(getGregorianYear(), month, day) : null;
    }

    /**
     * Writes the date in Thai, always in the Buddhist Era.
     *
     * @param style the style
     * @return {@code 15 มกราคม 2540}; {@code มกราคม 2540} if the day is unknown; {@code 2540} if only
     *         the year is known; {@link #LIFETIME_TEXT} for a lifetime date
     */
    public String format(Style style) {
        if (lifetime) {
            return LIFETIME_TEXT;
        }
        if (month == 0) {
            return String.valueOf(buddhistYear);
        }
        String monthName = (style == Style.MEDIUM ? MONTHS_SHORT : MONTHS_FULL)[month - 1];
        if (day == 0) {
            return monthName + " " + buddhistYear;
        }
        return day + " " + monthName + " " + buddhistYear;
    }

    /**
     * Whole years elapsed between this date, used as a birth date, and {@code today}.
     * An unknown month counts as January and an unknown day as the 1st.
     *
     * @param today the reference date
     * @return the age in years; 0 for a lifetime date or a birth date after {@code today}
     */
    public int ageYears(LocalDate today) {
        Period period = periodTo(today);
        return period == null ? 0 : period.getYears();
    }

    /**
     * The months part (0-11) of the age, that is, the months elapsed since the last birthday.
     * An unknown month counts as January and an unknown day as the 1st.
     *
     * @param today the reference date
     * @return the months part of the age; 0 for a lifetime date or a birth date after {@code today}
     */
    public int ageMonths(LocalDate today) {
        Period period = periodTo(today);
        return period == null ? 0 : period.getMonths();
    }

    private Period periodTo(LocalDate today) {
        if (lifetime) {
            return null;
        }
        LocalDate birth = LocalDate.of(getGregorianYear(), Math.max(month, 1), Math.max(day, 1));
        if (birth.isAfter(today)) {
            return null;
        }
        return Period.between(birth, today);
    }

    /**
     * @return the card representation, {@code yyyyMMdd}
     */
    @Override
    public String toString() {
        if (lifetime) {
            return LIFETIME_RAW;
        }
        return String.format("%04d%02d%02d", buddhistYear, month, day);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ThaiDate)) {
            return false;
        }
        ThaiDate other = (ThaiDate) o;
        return buddhistYear == other.buddhistYear && month == other.month
                && day == other.day && lifetime == other.lifetime;
    }

    @Override
    public int hashCode() {
        int result = buddhistYear;
        result = 31 * result + month;
        result = 31 * result + day;
        result = 31 * result + (lifetime ? 1 : 0);
        return result;
    }
}
