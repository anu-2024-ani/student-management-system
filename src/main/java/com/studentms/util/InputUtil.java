package com.studentms.util;

import java.util.Scanner;
import java.util.regex.Pattern;

/** Small helpers that read and validate what the user types. */
public final class InputUtil {

    private static final Scanner SC = new Scanner(System.in);
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");

    private InputUtil() { }

    /** Keeps asking until the user types something. */
    public static String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SC.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  This field cannot be empty.");
        }
    }

    /** Returns "" if the user just presses Enter. */
    public static String readOptional(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    public static String readEmail(String prompt) {
        while (true) {
            String value = readRequired(prompt);
            if (EMAIL.matcher(value).matches()) {
                return value;
            }
            System.out.println("  Enter a valid email, like name@example.com.");
        }
    }

    public static boolean isValidEmail(String value) {
        return EMAIL.matcher(value).matches();
    }

    /** Phone is optional: empty is fine, otherwise it must be 10 digits. */
    public static String readPhone(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (value.isEmpty() || PHONE.matcher(value).matches()) {
                return value;
            }
            System.out.println("  Phone must be exactly 10 digits, or leave it empty.");
        }
    }

    public static boolean isValidPhone(String value) {
        return PHONE.matcher(value).matches();
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readRequired(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("  Enter a whole number from " + min + " to " + max + ".");
        }
    }

    public static boolean isValidSemester(String value) {
        try {
            int n = Integer.parseInt(value);
            return n >= 1 && n <= 8;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean confirm(String prompt) {
        System.out.print(prompt + " (y/n): ");
        return SC.nextLine().trim().equalsIgnoreCase("y");
    }
}
