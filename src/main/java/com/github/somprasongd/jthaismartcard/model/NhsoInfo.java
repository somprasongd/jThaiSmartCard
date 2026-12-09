package com.github.somprasongd.jthaismartcard.model;

import com.github.somprasongd.jthaismartcard.format.ThaiDate;

/**
 * The NHSO (National Health Security Office) health insurance data stored on the card.
 *
 * <p>Dates are kept as the card stores them ({@code yyyyMMdd}, Buddhist Era).</p>
 */
public class NhsoInfo {

    private String mainRights;
    private String subRights;
    private String mainHospitalsName;
    private String subHospitalsName;
    private String paidType;
    private String dateOfIssue;
    private String dateOfExpiry;
    private String updateDate;
    private String changeHospitalAmount;

    public String getMainRights() {
        return mainRights;
    }

    public void setMainRights(String mainRights) {
        this.mainRights = mainRights;
    }

    public String getSubRights() {
        return subRights;
    }

    public void setSubRights(String subRights) {
        this.subRights = subRights;
    }

    public String getMainHospitalsName() {
        return mainHospitalsName;
    }

    public void setMainHospitalsName(String mainHospitalsName) {
        this.mainHospitalsName = mainHospitalsName;
    }

    public String getSubHospitalsName() {
        return subHospitalsName;
    }

    public void setSubHospitalsName(String subHospitalsName) {
        this.subHospitalsName = subHospitalsName;
    }

    public String getPaidType() {
        return paidType;
    }

    public void setPaidType(String paidType) {
        this.paidType = paidType;
    }

    public String getDateOfIssue() {
        return dateOfIssue;
    }

    public void setDateOfIssue(String dateOfIssue) {
        this.dateOfIssue = dateOfIssue;
    }

    public ThaiDate getIssueDate() {
        return ThaiDate.parseOrNull(dateOfIssue);
    }

    public String getFormattedDateOfIssue() {
        return ThaiDate.formatOrEmpty(dateOfIssue, ThaiDate.Style.FULL);
    }

    public String getDateOfExpiry() {
        return dateOfExpiry;
    }

    public void setDateOfExpiry(String dateOfExpiry) {
        this.dateOfExpiry = dateOfExpiry;
    }

    public ThaiDate getExpiryDate() {
        return ThaiDate.parseOrNull(dateOfExpiry);
    }

    public String getFormattedDateOfExpiry() {
        return ThaiDate.formatOrEmpty(dateOfExpiry, ThaiDate.Style.FULL);
    }

    /**
     * @deprecated misspelled; use {@link #getFormattedDateOfExpiry()}. Will be removed in 3.0.0.
     * @return the same as {@link #getFormattedDateOfExpiry()}
     */
    @Deprecated
    public String getFormattedDateOfExpirey() {
        return getFormattedDateOfExpiry();
    }

    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }

    public ThaiDate getUpdate() {
        return ThaiDate.parseOrNull(updateDate);
    }

    public String getFormattedUpdateDate() {
        return ThaiDate.formatOrEmpty(updateDate, ThaiDate.Style.FULL);
    }

    public String getChangeHospitalAmount() {
        return changeHospitalAmount;
    }

    public void setChangeHospitalAmount(String changeHospitalAmount) {
        this.changeHospitalAmount = changeHospitalAmount;
    }

    @Override
    public String toString() {
        return mainRights + " " + mainHospitalsName;
    }
}
