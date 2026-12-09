package com.github.somprasongd.jthaismartcard;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.github.somprasongd.jthaismartcard.codec.Hex;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/**
 * Proves that the typed tables of {@link CardLayout} send exactly the commands that the 1.x
 * {@code field.properties} did, byte for byte.
 */
class CardLayoutTest {

    private static Properties legacy() throws IOException {
        Properties properties = new Properties();
        try (InputStream in = CardLayoutTest.class.getResourceAsStream("/legacy-field.properties")) {
            assertNotNull(in, "legacy-field.properties is missing from the test resources");
            properties.load(in);
        }
        return properties;
    }

    private static <B> void assertSameAsLegacy(String legacyKey, List<CardLayout.Field<B>> fields) throws IOException {
        String[] entries = legacy().getProperty(legacyKey).split(",");
        List<String> expectedNames = new ArrayList<String>();
        for (String entry : entries) {
            expectedNames.add(entry.trim().split("=")[0]);
        }
        List<String> actualNames = new ArrayList<String>();
        for (CardLayout.Field<B> field : fields) {
            actualNames.add(field.name);
        }
        assertEquals(expectedNames, actualNames, legacyKey + " field names/order");

        for (int i = 0; i < entries.length; i++) {
            String[] nameAndCommands = entries[i].trim().split("=");
            String[] expectedCommands = nameAndCommands[1].split(":");
            CardLayout.Field<B> field = fields.get(i);
            assertEquals(expectedCommands.length, field.commands.length, legacyKey + "." + field.name + " command count");
            for (int c = 0; c < expectedCommands.length; c++) {
                assertArrayEquals(Hex.parse(expectedCommands[c]), field.commands[c],
                        legacyKey + "." + field.name + " command " + c);
            }
        }
    }

    @Test
    void currentCardTableMatchesTheLegacyPropertiesFile() throws IOException {
        assertSameAsLegacy("PersonalInfo", CardLayout.PERSONAL);
    }

    @Test
    void oldCardTableMatchesTheLegacyPropertiesFile() throws IOException {
        assertSameAsLegacy("OldPersonalInfo", CardLayout.OLD_PERSONAL);
    }

    @Test
    void nhsoTableMatchesTheLegacyPropertiesFile() throws IOException {
        assertSameAsLegacy("NhsoInfo", CardLayout.NHSO);
    }

    @Test
    void selectionAndLaserCommandsMatchVersion1() {
        assertArrayEquals(Hex.parse("00A4040008A000000054480011"), CardLayout.SELECT_OLD_MOI);
        assertArrayEquals(Hex.parse("00A4040008A000000054480001"), CardLayout.SELECT_MOI);
        assertArrayEquals(Hex.parse("00A4040008A000000054480083"), CardLayout.SELECT_NHSO);
        assertArrayEquals(Hex.parse("00A4040008A000000084060002"), CardLayout.SELECT_ADM);
        assertArrayEquals(new byte[]{-128, 0, 0, 0, -128}, CardLayout.READ_LASER_ID);
    }

    @Test
    void thePhotoFillsTheWholePhotoArea() {
        CardLayout.Field<?> photo = CardLayout.PERSONAL.get(CardLayout.PERSONAL.size() - 1);
        int total = 0;
        for (byte[] command : photo.commands) {
            total += command[6] & 0xFF;
        }
        assertEquals(5120, total);
    }

    @Test
    void oneByteCodesAcceptAsciiAndBinaryDigits() {
        assertEquals("1", CardLayout.code(new byte[]{'1'}));
        assertEquals("2", CardLayout.code(new byte[]{'2'}));
        assertEquals("1", CardLayout.code(new byte[]{1}));
        assertEquals("2", CardLayout.code(new byte[]{2}));
        assertEquals("", CardLayout.code(new byte[]{0}));
        assertEquals("", CardLayout.code(new byte[]{' '}));
        assertEquals("", CardLayout.code(new byte[0]));
    }
}
