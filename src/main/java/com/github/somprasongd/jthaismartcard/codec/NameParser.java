package com.github.somprasongd.jthaismartcard.codec;

import com.github.somprasongd.jthaismartcard.model.Name;

/**
 * Parses the name fields of the card.
 *
 * <p>A name is stored as {@code title#first name#middle name#last name}. Empty parts are kept
 * (so an empty middle name stays empty) and trailing empty parts are not dropped.</p>
 */
public final class NameParser {

    private static final String SEPARATOR = "#";

    private NameParser() {
    }

    /**
     * Parses a Thai name field.
     *
     * @param raw the decoded field, may be {@code null}
     * @return the name, never {@code null}
     */
    public static Name parseThai(String raw) {
        return parse(raw, false);
    }

    /**
     * Parses an English name field.
     *
     * @param raw the decoded field, may be {@code null}
     * @return the name, never {@code null}
     */
    public static Name parseEnglish(String raw) {
        return parse(raw, true);
    }

    private static Name parse(String raw, boolean latin) {
        String text = Tis620.strip(raw);
        if (text.isEmpty()) {
            return new Name("", "", "", "", latin);
        }
        String[] parts = text.split(SEPARATOR, -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = Tis620.strip(parts[i]);
        }
        switch (parts.length) {
            case 1:
                return new Name("", parts[0], "", "", latin);
            case 2:
                return new Name(parts[0], parts[1], "", "", latin);
            case 3:
                return new Name(parts[0], parts[1], "", parts[2], latin);
            default:
                StringBuilder last = new StringBuilder(parts[3]);
                for (int i = 4; i < parts.length; i++) {
                    if (!parts[i].isEmpty()) {
                        if (last.length() > 0) {
                            last.append(' ');
                        }
                        last.append(parts[i]);
                    }
                }
                return new Name(parts[0], parts[1], parts[2], last.toString(), latin);
        }
    }
}
