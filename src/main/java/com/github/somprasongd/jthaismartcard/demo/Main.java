package com.github.somprasongd.jthaismartcard.demo;

import com.github.somprasongd.jthaismartcard.CardReadException;
import com.github.somprasongd.jthaismartcard.NoCardException;
import com.github.somprasongd.jthaismartcard.ReadOptions;
import com.github.somprasongd.jthaismartcard.ThaiIdCardReader;
import com.github.somprasongd.jthaismartcard.model.NhsoInfo;
import com.github.somprasongd.jthaismartcard.model.PersonalInfo;

/**
 * Command-line demo: reads the card in the first reader that holds one and prints a few fields.
 * It prints personal data to the console; run it only with your own card.
 *
 * <pre>
 * java -cp target/jthaismartcard-2.0.0-SNAPSHOT.jar com.github.somprasongd.jthaismartcard.demo.Main
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ThaiIdCardReader reader = new ThaiIdCardReader();
        try {
            PersonalInfo info = reader.read(ReadOptions.defaults().withPicture(false));
            System.out.println(info.getThaiName());
            System.out.println(info.getEngName());
            System.out.println(info.getAddress());
            System.out.println(info.getFormattedBod());
            System.out.println(info.getFormattedDateOfIssue());
            System.out.println(info.getFormattedDateOfExpiry());
            System.out.println(info.getLaserId());
            NhsoInfo nhso = info.getNhsoInfo();
            if (nhso != null) {
                System.out.println(nhso.getMainRights());
                System.out.println(nhso.getMainHospitalsName());
            }
        } catch (NoCardException e) {
            System.err.println("No card: " + e.getMessage());
            System.exit(2);
        } catch (CardReadException e) {
            System.err.println("Cannot read the card: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause());
            }
            System.exit(1);
        }
    }
}
