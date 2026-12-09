package com.github.somprasongd.jthaismartcard.model;

import com.github.somprasongd.jthaismartcard.format.ThaiDate;
import java.time.LocalDate;

/**
 * The personal data stored on a Thai national ID card.
 *
 * <p>Dates are kept exactly as the card stores them ({@code yyyyMMdd}, Buddhist Era). Use the
 * {@code getFormatted...} methods to display them and the {@code ...Date()} methods
 * ({@link ThaiDate}) to work with them. A field that was not read, for example the photo when it
 * was not requested, is {@code null}.</p>
 *
 * <p>This type holds personal data. Treat instances as sensitive: do not log or persist them
 * without a legal basis.</p>
 */
public class PersonalInfo {

    /** The card type is not known. */
    public static final int CARD_UNKNOWN = 20;
    /** An old card (ST DP66-B chip). */
    public static final int CARD_ST_DP66_B = 24;
    /** A current card (JCOP 3.1 chip). */
    public static final int CARD_JCOP_31 = 26;

    private String pid;
    private Name thaiName;
    private Name engName;
    private String bod;
    private String sex;
    private String dateOfIssue;
    private String dateOfExpiry;
    private byte[] facesImage;
    private Address address;
    private String laserId;
    private boolean oldCard = false;
    private NhsoInfo nhsoInfo;
    private int cardType = CARD_UNKNOWN;

    /**
     * @return the 13-digit citizen ID
     */
    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Name getThaiName() {
        return thaiName;
    }

    public void setThaiName(Name thaiName) {
        this.thaiName = thaiName;
    }

    public Name getEngName() {
        return engName;
    }

    public void setEngName(Name engName) {
        this.engName = engName;
    }

    /**
     * @return the birth date as stored on the card ({@code yyyyMMdd}, Buddhist Era)
     */
    public String getBod() {
        return bod;
    }

    public void setBod(String bod) {
        this.bod = bod;
    }

    /**
     * @return the birth date, or {@code null} if it is missing or not a valid card date
     */
    public ThaiDate getBirthDate() {
        return ThaiDate.parseOrNull(bod);
    }

    /**
     * @return the birth date written in Thai (for example {@code 15 มกราคม 2540}), or the empty
     *         string if it is missing or not a valid card date
     */
    public String getFormattedBod() {
        return ThaiDate.formatOrEmpty(bod, ThaiDate.Style.FULL);
    }

    /**
     * @return the sex code as stored on the card: {@code "1"} male, {@code "2"} female
     */
    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    /**
     * @return the sex in Thai (ชาย, หญิง), or the empty string if unknown
     */
    public String getSexDesc() {
        if ("1".equals(sex)) {
            return "ชาย";
        }
        if ("2".equals(sex)) {
            return "หญิง";
        }
        return "";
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

    /**
     * @return the expiry date as stored on the card; {@code 99999999} means a lifetime card
     */
    public String getDateOfExpiry() {
        return dateOfExpiry;
    }

    public void setDateOfExpiry(String dateOfExpiry) {
        this.dateOfExpiry = dateOfExpiry;
    }

    public ThaiDate getExpiryDate() {
        return ThaiDate.parseOrNull(dateOfExpiry);
    }

    /**
     * @return the expiry date written in Thai; {@code ตลอดชีพ} for a lifetime card
     */
    public String getFormattedDateOfExpiry() {
        return ThaiDate.formatOrEmpty(dateOfExpiry, ThaiDate.Style.FULL);
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    /**
     * @return the photo as JPEG bytes (a copy), an empty array if the card holds no photo, or
     *         {@code null} if the photo was not read
     */
    public byte[] getFacesImage() {
        return facesImage == null ? null : facesImage.clone();
    }

    public void setFacesImage(byte[] facesImage) {
        this.facesImage = facesImage == null ? null : facesImage.clone();
    }

    /**
     * @return the laser ID printed on the back of the card, or {@code null} if it was not read or
     *         the card does not provide it
     */
    public String getLaserId() {
        return laserId;
    }

    public void setLaserId(String laserId) {
        this.laserId = laserId;
    }

    /**
     * @return {@code true} if the card was read as an old (ST DP66-B) card
     */
    public boolean isOldCard() {
        return oldCard;
    }

    public void setOldCard(boolean oldCard) {
        this.oldCard = oldCard;
    }

    /**
     * @return the NHSO (health insurance) data, or {@code null} if it was not read or the card has none
     */
    public NhsoInfo getNhsoInfo() {
        return nhsoInfo;
    }

    public void setNhsoInfo(NhsoInfo nhsoInfo) {
        this.nhsoInfo = nhsoInfo;
    }

    /**
     * @return one of {@link #CARD_UNKNOWN}, {@link #CARD_ST_DP66_B}, {@link #CARD_JCOP_31}
     */
    public int getCardType() {
        return cardType;
    }

    public void setCardType(int cardType) {
        this.cardType = cardType;
    }

    /**
     * @return the age in whole years today; 0 if the birth date is unknown or in the future
     */
    public int getAgeYear() {
        return getAgeYear(LocalDate.now());
    }

    /**
     * @param today the reference date
     * @return the age in whole years on {@code today}; 0 if the birth date is unknown or after it
     */
    public int getAgeYear(LocalDate today) {
        ThaiDate birth = getBirthDate();
        return birth == null ? 0 : birth.ageYears(today);
    }

    /**
     * @return the months since the last birthday (0-11) today; 0 if the birth date is unknown
     */
    public int getAgeMonth() {
        return getAgeMonth(LocalDate.now());
    }

    /**
     * @param today the reference date
     * @return the months since the last birthday (0-11) on {@code today}; 0 if the birth date is unknown
     */
    public int getAgeMonth(LocalDate today) {
        ThaiDate birth = getBirthDate();
        return birth == null ? 0 : birth.ageMonths(today);
    }

    @Override
    public String toString() {
        return (thaiName == null ? "" : thaiName.toString()) + " " + (pid == null ? "" : pid);
    }
}
