package com.github.somprasongd.jthaismartcard.model;

import java.util.Objects;

/**
 * The registered address on the card. A part that is not on the card is the empty string.
 */
public class Address {

    private String houseNo = "";
    private String moo = "";
    private String alley = "";
    private String soi = "";
    private String road = "";
    private String subdistrict = "";
    private String district = "";
    private String province = "";

    private String address = "";

    public Address() {
    }

    public Address(String houseNo, String moo, String soi, String road, String subdistrict, String district, String province) {
        this.houseNo = nullToEmpty(houseNo);
        this.moo = nullToEmpty(moo);
        this.soi = nullToEmpty(soi);
        this.road = nullToEmpty(road);
        this.subdistrict = nullToEmpty(subdistrict);
        this.district = nullToEmpty(district);
        this.province = nullToEmpty(province);
    }

    public String getHouseNo() {
        return houseNo;
    }

    public void setHouseNo(String houseNo) {
        this.houseNo = nullToEmpty(houseNo);
    }

    public String getMoo() {
        return moo;
    }

    public void setMoo(String moo) {
        this.moo = nullToEmpty(moo);
    }

    /**
     * @return the alley (ตรอก)
     */
    public String getAlley() {
        return alley;
    }

    public void setAlley(String alley) {
        this.alley = nullToEmpty(alley);
    }

    public String getSoi() {
        return soi;
    }

    public void setSoi(String soi) {
        this.soi = nullToEmpty(soi);
    }

    public String getRoad() {
        return road;
    }

    public void setRoad(String road) {
        this.road = nullToEmpty(road);
    }

    /**
     * @return the subdistrict (ตำบล) or, in Bangkok, the khwaeng (แขวง)
     */
    public String getSubdistrict() {
        return subdistrict;
    }

    public void setSubdistrict(String subdistrict) {
        this.subdistrict = nullToEmpty(subdistrict);
    }

    /**
     * @return the district (อำเภอ) or, in Bangkok, the khet (เขต)
     */
    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = nullToEmpty(district);
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = nullToEmpty(province);
    }

    /**
     * @return the whole address as printed on the card, parts separated by a space
     */
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = nullToEmpty(address);
    }

    @Override
    public String toString() {
        return address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Address)) {
            return false;
        }
        Address other = (Address) o;
        return houseNo.equals(other.houseNo) && moo.equals(other.moo) && alley.equals(other.alley)
                && soi.equals(other.soi) && road.equals(other.road) && subdistrict.equals(other.subdistrict)
                && district.equals(other.district) && province.equals(other.province) && address.equals(other.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(houseNo, moo, alley, soi, road, subdistrict, district, province, address);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
