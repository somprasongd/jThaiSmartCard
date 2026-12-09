package com.github.somprasongd.jthaismartcard.codec;

import com.github.somprasongd.jthaismartcard.model.Address;

/**
 * Parses the address field of the card.
 *
 * <p>The field is a list of parts separated by {@code #}. The house number is the first part
 * and has no keyword; every other part starts with a Thai keyword (หมู่ที่, ตรอก, ซอย, ถนน, ตำบล,
 * อำเภอ, แขวง, เขต, จังหวัด). Bangkok is stored as the bare word กรุงเทพมหานคร.</p>
 */
public final class AddressParser {

    static final String MOO = "หมู่ที่";
    static final String ALLEY = "ตรอก";
    static final String SOI = "ซอย";
    static final String ROAD = "ถนน";
    static final String SUBDISTRICT = "ตำบล";
    static final String DISTRICT = "อำเภอ";
    static final String KHWAENG = "แขวง";
    static final String KHET = "เขต";
    static final String PROVINCE = "จังหวัด";
    static final String BANGKOK = "กรุงเทพมหานคร";

    private AddressParser() {
    }

    /**
     * Parses an address field.
     *
     * @param raw the decoded field, may be {@code null}
     * @return the address, never {@code null}
     */
    public static Address parse(String raw) {
        Address address = new Address();
        String text = Tis620.strip(raw);
        if (text.isEmpty()) {
            return address;
        }
        StringBuilder full = new StringBuilder();
        boolean first = true;
        for (String part : text.split("#", -1)) {
            String token = Tis620.strip(part);
            if (token.isEmpty()) {
                continue;
            }
            if (full.length() > 0) {
                full.append(' ');
            }
            full.append(token);
            if (!assignKeywordPart(address, token) && first) {
                address.setHouseNo(token);
            }
            first = false;
        }
        address.setAddress(full.toString());
        return address;
    }

    private static boolean assignKeywordPart(Address address, String token) {
        if (token.equals(BANGKOK)) {
            address.setProvince(token);
            return true;
        }
        String value;
        if ((value = valueAfter(token, MOO)) != null) {
            address.setMoo(value);
        } else if ((value = valueAfter(token, ALLEY)) != null) {
            address.setAlley(value);
        } else if ((value = valueAfter(token, SOI)) != null) {
            address.setSoi(value);
        } else if ((value = valueAfter(token, ROAD)) != null) {
            address.setRoad(value);
        } else if ((value = valueAfter(token, SUBDISTRICT)) != null) {
            address.setSubdistrict(value);
        } else if ((value = valueAfter(token, KHWAENG)) != null) {
            address.setSubdistrict(value);
        } else if ((value = valueAfter(token, DISTRICT)) != null) {
            address.setDistrict(value);
        } else if ((value = valueAfter(token, KHET)) != null) {
            address.setDistrict(value);
        } else if ((value = valueAfter(token, PROVINCE)) != null) {
            address.setProvince(value);
        } else {
            return false;
        }
        return true;
    }

    private static String valueAfter(String token, String keyword) {
        if (token.startsWith(keyword)) {
            return Tis620.strip(token.substring(keyword.length()));
        }
        return null;
    }
}
