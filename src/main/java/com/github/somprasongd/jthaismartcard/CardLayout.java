package com.github.somprasongd.jthaismartcard;

import com.github.somprasongd.jthaismartcard.codec.AddressParser;
import com.github.somprasongd.jthaismartcard.codec.Hex;
import com.github.somprasongd.jthaismartcard.codec.JpegExtractor;
import com.github.somprasongd.jthaismartcard.codec.NameParser;
import com.github.somprasongd.jthaismartcard.codec.Tis620;
import com.github.somprasongd.jthaismartcard.model.NhsoInfo;
import com.github.somprasongd.jthaismartcard.model.PersonalInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Where each piece of data lives on the card, and how to decode it. This replaces the former
 * {@code field.properties} file and the reflection that read it: the tables are typed, checked by
 * the compiler and immutable.
 *
 * <p>Every field is read with one or more commands {@code 80 B0 <offset hi> <offset lo> 02 <hi> <length>}.
 * The tables are verified against the 1.x {@code field.properties} by a test.</p>
 */
final class CardLayout {

    /** Applet selection commands. */
    static final byte[] SELECT_OLD_MOI = Hex.parse("00 A4 04 00 08 A0 00 00 00 54 48 00 11");
    static final byte[] SELECT_MOI = Hex.parse("00 A4 04 00 08 A0 00 00 00 54 48 00 01");
    static final byte[] SELECT_NHSO = Hex.parse("00 A4 04 00 08 A0 00 00 00 54 48 00 83");
    static final byte[] SELECT_ADM = Hex.parse("00 A4 04 00 08 A0 00 00 00 84 06 00 02");

    /** Reads the laser ID once the ADM applet is selected. */
    static final byte[] READ_LASER_ID = Hex.parse("80 00 00 00 80");

    /** Asks the card for the response it announced with status {@code 61 xx}. */
    static final byte GET_RESPONSE_CLA = 0x00;
    static final byte GET_RESPONSE_INS = (byte) 0xC0;

    /** Sets one property of {@code B} from the raw bytes of a field. */
    interface Setter<B> {

        void set(B bean, byte[] raw);
    }

    /** One field: its name, the commands that read it and how to decode it. */
    static final class Field<B> {

        final String name;
        final byte[][] commands;
        final boolean photo;
        final Setter<B> setter;

        Field(String name, byte[][] commands, boolean photo, Setter<B> setter) {
            this.name = name;
            this.commands = commands;
            this.photo = photo;
            this.setter = setter;
        }
    }

    /** Fields of the current card. */
    static final List<Field<PersonalInfo>> PERSONAL = personal(0x00, 0x00);

    /**
     * Fields of the old (ST DP66-B) card. They are the 1.x table, unchanged, including that the
     * English name is requested with {@code 02 00 64} while the other fields use {@code 02 01 xx}.
     * That table has not been checked on a real old card by the maintainers.
     */
    static final List<Field<PersonalInfo>> OLD_PERSONAL = personal(0x01, 0x00);

    /** Fields of the NHSO applet. */
    static final List<Field<NhsoInfo>> NHSO = nhso();

    private CardLayout() {
    }

    /**
     * Decodes a one-byte code (sex, paid type, ...). The card stores an ASCII digit; a raw binary
     * value 1-9 is accepted as the same digit, because trimming it as padding would lose it.
     */
    static String code(byte[] raw) {
        if (raw.length == 1 && raw[0] >= 1 && raw[0] <= 9) {
            return String.valueOf((int) raw[0]);
        }
        return Tis620.decodeTrimmed(raw);
    }

    private static byte[] read(int offset, int length, int hi) {
        return new byte[]{
            (byte) 0x80, (byte) 0xB0, (byte) (offset >> 8), (byte) offset, 0x02, (byte) hi, (byte) length};
    }

    private static byte[][] single(int offset, int length, int hi) {
        return new byte[][]{read(offset, length, hi)};
    }

    /** The photo is 5120 bytes: 25 chunks of 200 bytes and a last one of 120 bytes. */
    private static byte[][] photo(int hi) {
        final int first = 0x0179;
        final int chunk = 200;
        final int chunks = 25;
        byte[][] commands = new byte[chunks + 1][];
        for (int i = 0; i < chunks; i++) {
            commands[i] = read(first + i * chunk, chunk, hi);
        }
        commands[chunks] = read(first + chunks * chunk, 120, hi);
        return commands;
    }

    private static List<Field<PersonalInfo>> personal(int hi, int engNameHi) {
        List<Field<PersonalInfo>> f = new ArrayList<Field<PersonalInfo>>();
        f.add(new Field<PersonalInfo>("pid", single(0x0004, 0x0D, hi), false, (p, raw) -> p.setPid(Tis620.decodeTrimmed(raw))));
        f.add(new Field<PersonalInfo>("thaiName", single(0x0011, 0x64, hi), false, (p, raw) -> p.setThaiName(NameParser.parseThai(Tis620.decode(raw)))));
        f.add(new Field<PersonalInfo>("engName", single(0x0075, 0x64, engNameHi), false, (p, raw) -> p.setEngName(NameParser.parseEnglish(Tis620.decode(raw)))));
        f.add(new Field<PersonalInfo>("bod", single(0x00D9, 0x08, hi), false, (p, raw) -> p.setBod(Tis620.decodeTrimmed(raw))));
        f.add(new Field<PersonalInfo>("address", single(0x1579, 0xA0, hi), false, (p, raw) -> p.setAddress(AddressParser.parse(Tis620.decode(raw)))));
        f.add(new Field<PersonalInfo>("dateOfIssue", single(0x0167, 0x08, hi), false, (p, raw) -> p.setDateOfIssue(Tis620.decodeTrimmed(raw))));
        f.add(new Field<PersonalInfo>("dateOfExpiry", single(0x016F, 0x08, hi), false, (p, raw) -> p.setDateOfExpiry(Tis620.decodeTrimmed(raw))));
        f.add(new Field<PersonalInfo>("sex", single(0x00E1, 0x01, hi), false, (p, raw) -> p.setSex(code(raw))));
        f.add(new Field<PersonalInfo>("facesImage", photo(hi), true, (p, raw) -> p.setFacesImage(JpegExtractor.extract(raw))));
        return Collections.unmodifiableList(f);
    }

    private static Field<NhsoInfo> text(String name, int offset, int length, Setter<NhsoInfo> setter) {
        return new Field<NhsoInfo>(name, single(offset, length, 0x00), false, setter);
    }

    private static List<Field<NhsoInfo>> nhso() {
        List<Field<NhsoInfo>> f = new ArrayList<Field<NhsoInfo>>();
        f.add(text("mainRights", 0x0004, 0x3C, (n, raw) -> n.setMainRights(Tis620.decodeTrimmed(raw))));
        f.add(text("subRights", 0x0040, 0x64, (n, raw) -> n.setSubRights(Tis620.decodeTrimmed(raw))));
        f.add(text("mainHospitalsName", 0x00A4, 0x50, (n, raw) -> n.setMainHospitalsName(Tis620.decodeTrimmed(raw))));
        f.add(text("subHospitalsName", 0x00F4, 0x50, (n, raw) -> n.setSubHospitalsName(Tis620.decodeTrimmed(raw))));
        f.add(text("paidType", 0x0144, 0x01, (n, raw) -> n.setPaidType(code(raw))));
        f.add(text("dateOfIssue", 0x0145, 0x08, (n, raw) -> n.setDateOfIssue(Tis620.decodeTrimmed(raw))));
        f.add(text("dateOfExpiry", 0x014D, 0x08, (n, raw) -> n.setDateOfExpiry(Tis620.decodeTrimmed(raw))));
        f.add(text("updateDate", 0x0155, 0x08, (n, raw) -> n.setUpdateDate(Tis620.decodeTrimmed(raw))));
        f.add(text("changeHospitalAmount", 0x015D, 0x01, (n, raw) -> n.setChangeHospitalAmount(code(raw))));
        return Collections.unmodifiableList(f);
    }
}
