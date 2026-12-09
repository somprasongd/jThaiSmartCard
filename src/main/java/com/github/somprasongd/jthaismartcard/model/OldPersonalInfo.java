package com.github.somprasongd.jthaismartcard.model;

/**
 * Marker type that used to select the old-card field table.
 *
 * @deprecated no longer used: the reader always returns {@link PersonalInfo}, and
 *             {@link PersonalInfo#isOldCard()} tells the card generation. Will be removed in 3.0.0.
 */
@Deprecated
public class OldPersonalInfo extends PersonalInfo {
}
