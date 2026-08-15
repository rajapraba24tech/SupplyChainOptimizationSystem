package com.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.Scanner;

public class ApplicationUtil {

    private static final Random random = new Random();
    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // NOTE: every table's *_id column is VARCHAR(10). The old version produced
    // 4 + 4 + 4 = 12 characters, which MySQL silently truncated (or rejected,
    // depending on sql_mode) causing "Data too long for column" / mismatched
    // ID failures on almost every insert. Format below is fixed at exactly 10
    // characters: 2 (type) + 2 (name) + 6 (digits), and is collision-checked
    // by the caller via isXxxExists()/retrieve() where applicable.
    public static String generateUniqueId(String serviceType, String name) {
        String typePart = serviceType == null ? "GN" : serviceType.toUpperCase();

        if (typePart.length() >= 2) {
            typePart = typePart.substring(0, 2);
        } else {
            typePart = String.format("%-2s", typePart).replace(' ', 'X');
        }

        String namePart = name == null ? "NA" : name.replaceAll("[^A-Za-z0-9]", "").toUpperCase();

        if (namePart.length() >= 2) {
            namePart = namePart.substring(0, 2);
        } else if (namePart.isEmpty()) {
            namePart = "XX";
        } else {
            namePart = String.format("%-2s", namePart).replace(' ', 'X');
        }

        int number = 100000 + random.nextInt(900000); // 6 digits

        return typePart + namePart + number;
    }

    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(formatter);
    }

    // NOTE: several menu loops in UserInterface wrap their entire body -
    // including this readInt/readString call - in a generic "catch (Exception e)"
    // that prints an error and loops back to try again. If the input stream
    // ever hits EOF (piped input runs out, Ctrl+D, terminal disconnects),
    // Scanner.nextLine() throws NoSuchElementException on every subsequent
    // call. Those menu catch blocks would swallow it and immediately retry,
    // spinning in a tight infinite loop that pegs the CPU and floods the
    // console. Checking hasNextLine() first and exiting cleanly here is a
    // single choke point that protects every menu without having to touch
    // all ~27 loops individually.
    private static void exitIfNoMoreInput(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("\n>>>Input stream closed. Exiting application.<<<");
            System.exit(0);
        }
    }

    public static int readInt(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            exitIfNoMoreInput(scanner);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    public static double readDouble(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            exitIfNoMoreInput(scanner);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Try again.");
            }
        }
    }

    public static String readString(Scanner scanner, String message) {
        System.out.print(message);
        exitIfNoMoreInput(scanner);
        return scanner.nextLine();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^[0-9]{10}$");
    }
}