package com.github.somprasongd.jthaismartcard.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.somprasongd.jthaismartcard.model.Address;
import org.junit.jupiter.api.Test;

class AddressParserTest {

    @Test
    void parsesAProvincialAddress() {
        Address a = AddressParser.parse("99/9#หมู่ที่ 4#ซอยสุขใจ#ถนนสุขุมวิท#ตำบลบางนา#อำเภอบางนา#จังหวัดสมุทรปราการ");
        assertEquals("99/9", a.getHouseNo());
        assertEquals("4", a.getMoo());
        assertEquals("สุขใจ", a.getSoi());
        assertEquals("สุขุมวิท", a.getRoad());
        assertEquals("บางนา", a.getSubdistrict());
        assertEquals("บางนา", a.getDistrict());
        assertEquals("สมุทรปราการ", a.getProvince());
        assertEquals("99/9 หมู่ที่ 4 ซอยสุขใจ ถนนสุขุมวิท ตำบลบางนา อำเภอบางนา จังหวัดสมุทรปราการ", a.getAddress());
        assertEquals(a.getAddress(), a.toString());
    }

    @Test
    void parsesABangkokAddress() {
        Address a = AddressParser.parse("12#ถนนสีลม#แขวงสุริยวงศ์#เขตบางรัก#กรุงเทพมหานคร");
        assertEquals("12", a.getHouseNo());
        assertEquals("สีลม", a.getRoad());
        assertEquals("สุริยวงศ์", a.getSubdistrict());
        assertEquals("บางรัก", a.getDistrict());
        assertEquals("กรุงเทพมหานคร", a.getProvince());
    }

    @Test
    void acceptsBangkokWrittenWithTheProvinceKeyword() {
        assertEquals("กรุงเทพมหานคร", AddressParser.parse("12#จังหวัดกรุงเทพมหานคร").getProvince());
    }

    @Test
    void parsesTheAlley() {
        Address a = AddressParser.parse("5#ตรอกสุขใจ#ตำบลก#อำเภอข#จังหวัดค");
        assertEquals("สุขใจ", a.getAlley());
        assertEquals("5", a.getHouseNo());
    }

    @Test
    void anyFirstPartIsTheHouseNumber() {
        // the 1.x pattern only accepted digits and slashes, and lost these
        String[] houseNumbers = {"99/9-10", "12ก", "123 ห้อง 4/5", "88-90", "ร้อยเอ็ด", "9/99/999"};
        for (String houseNo : houseNumbers) {
            Address a = AddressParser.parse(houseNo + "#หมู่ที่ 1#ตำบลก#อำเภอข#จังหวัดค");
            assertEquals(houseNo, a.getHouseNo(), houseNo);
            assertEquals("1", a.getMoo(), houseNo);
        }
    }

    @Test
    void aMissingHouseNumberIsNotInventedFromAnotherPart() {
        Address a = AddressParser.parse("หมู่ที่ 1#ตำบลก#อำเภอข#จังหวัดค");
        assertEquals("", a.getHouseNo());
        assertEquals("1", a.getMoo());
    }

    @Test
    void aVillageNameIsNotMistakenForAMoo() {
        Address a = AddressParser.parse("7#หมู่บ้านสุขสันต์#หมู่ที่ 3#ตำบลก");
        assertEquals("3", a.getMoo());
        assertEquals("7 หมู่บ้านสุขสันต์ หมู่ที่ 3 ตำบลก", a.getAddress());
    }

    @Test
    void skipsEmptyPartsAndPadding() {
        Address a = AddressParser.parse("1##หมู่ที่ 2#  #ตำบลก\0\0\0");
        assertEquals("1 หมู่ที่ 2 ตำบลก", a.getAddress());
        assertEquals("ก", a.getSubdistrict());
    }

    @Test
    void emptyAndNullGiveAnEmptyAddress() {
        for (String raw : new String[]{null, "", "\0\0\0"}) {
            Address a = AddressParser.parse(raw);
            assertEquals("", a.getAddress());
            assertEquals("", a.getHouseNo());
            assertEquals("", a.getProvince());
        }
    }

    /**
     * The keywords are Thai literals in a UTF-8 source file. This guards against the file being
     * compiled with a different encoding, which is what made the 1.x build depend on TIS-620.
     */
    @Test
    void keywordsAreRealThaiText() {
        assertEquals("กรุงเทพมหานคร", AddressParser.BANGKOK);
        assertEquals("หมู่ที่", AddressParser.MOO);
        assertEquals("ตรอก", AddressParser.ALLEY);
        assertEquals("ซอย", AddressParser.SOI);
        assertEquals("ถนน", AddressParser.ROAD);
        assertEquals("ตำบล", AddressParser.SUBDISTRICT);
        assertEquals("อำเภอ", AddressParser.DISTRICT);
        assertEquals("แขวง", AddressParser.KHWAENG);
        assertEquals("เขต", AddressParser.KHET);
        assertEquals("จังหวัด", AddressParser.PROVINCE);
    }
}
