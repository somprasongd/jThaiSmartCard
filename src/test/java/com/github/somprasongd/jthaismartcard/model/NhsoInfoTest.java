package com.github.somprasongd.jthaismartcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class NhsoInfoTest {

    @Test
    void formatsDatesAndToleratesMissingOnes() {
        NhsoInfo n = new NhsoInfo();
        assertEquals("", n.getFormattedDateOfIssue());
        assertEquals("", n.getFormattedDateOfExpiry());
        assertEquals("", n.getFormattedUpdateDate());

        n.setDateOfIssue("25640101");
        n.setDateOfExpiry("25721200");
        n.setUpdateDate("");
        assertEquals("1 มกราคม 2564", n.getFormattedDateOfIssue());
        assertEquals("ธันวาคม 2572", n.getFormattedDateOfExpiry());
        assertEquals("", n.getFormattedUpdateDate());
    }

    @Test
    void theMisspelledMethodStillWorks() {
        NhsoInfo n = new NhsoInfo();
        n.setDateOfExpiry("25721231");
        assertEquals(n.getFormattedDateOfExpiry(), n.getFormattedDateOfExpirey());
    }

    @Test
    void toStringNamesTheRightAndTheHospital() {
        NhsoInfo n = new NhsoInfo();
        n.setMainRights("A");
        n.setMainHospitalsName("B");
        assertEquals("A B", n.toString());
    }
}
