package util;

import java.util.Random;

/**
 * Lop sinh ma ve ngau nhien theo dinh dang TK-XXXXXX.
 * Vi du: TK-A12345, TK-K90412
 */
public class TicketCodeGenerator {

    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final Random RANDOM = new Random();

    /**
     * Sinh ngau nhien 1 ma ve theo dinh dang TK-[1 chu cai][5 chu so].
     */
    public static String generateCode() {
        // Chon ngau nhien 1 chu cai tu A den Z
        char randomLetter = LETTERS.charAt(RANDOM.nextInt(LETTERS.length()));

        // Sinh so ngau nhien tu 10000 den 99999 (luon du 5 chu so)
        int randomNumber = 10000 + RANDOM.nextInt(90000);

        return "TK-" + randomLetter + randomNumber;
    }
}