package com.github.somprasongd.jthaismartcard.model;

import java.util.Objects;

/**
 * A person's name as printed on the card: title, first, middle and last name.
 *
 * <p>No part is ever {@code null}; a missing part is the empty string.</p>
 */
public class Name {

    private String title = "";
    private String firstName = "";
    private String midName = "";
    private String lastName = "";
    private boolean latin;

    public Name() {
    }

    public Name(String title, String firstName, String midName, String lastName) {
        this(title, firstName, midName, lastName, false);
    }

    /**
     * @param latin {@code true} for an English name, which is written with spaces between all parts
     */
    public Name(String title, String firstName, String midName, String lastName, boolean latin) {
        this.title = nullToEmpty(title);
        this.firstName = nullToEmpty(firstName);
        this.midName = nullToEmpty(midName);
        this.lastName = nullToEmpty(lastName);
        this.latin = latin;
    }

    public String getTitle() {
        return title;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMidName() {
        return midName;
    }

    public String getLastName() {
        return lastName;
    }

    /**
     * @return {@code true} if this is an English name
     */
    public boolean isLatin() {
        return latin;
    }

    public void setTitle(String title) {
        this.title = nullToEmpty(title);
    }

    public void setFirstName(String firstName) {
        this.firstName = nullToEmpty(firstName);
    }

    public void setMidName(String midName) {
        this.midName = nullToEmpty(midName);
    }

    public void setLastName(String lastName) {
        this.lastName = nullToEmpty(lastName);
    }

    /**
     * Writes the full name. A Thai title is attached to the first name ("นายสมชาย ใจดี"); an
     * English name has a space after every part ("Mr. Somchai Jaidee").
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(title);
        if (latin && !title.isEmpty() && !firstName.isEmpty()) {
            sb.append(' ');
        }
        sb.append(firstName);
        appendWord(sb, midName);
        appendWord(sb, lastName);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Name)) {
            return false;
        }
        Name other = (Name) o;
        return latin == other.latin
                && title.equals(other.title)
                && firstName.equals(other.firstName)
                && midName.equals(other.midName)
                && lastName.equals(other.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, firstName, midName, lastName, latin);
    }

    private static void appendWord(StringBuilder sb, String word) {
        if (!word.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(word);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
