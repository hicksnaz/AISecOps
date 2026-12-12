package aisecops;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads input from the keyboard and keeps asking until the input is valid.
 */
public class InputHelper {
    private Scanner scanner;

    // default constructor: reads from the keyboard
    public InputHelper() {
        this(new Scanner(System.in));
    }

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // overloaded: plain line...
    public String readLine(String prompt) {
        System.out.print(prompt + ": ");
        if (!scanner.hasNextLine()) {
            // input was closed (for example end of a redirected file) - everything is already saved
            System.out.println();
            System.out.println("No more input. Goodbye!");
            System.exit(0);
        }
        // "|" separates fields in the data files, so it is not allowed in input
        return scanner.nextLine().replace("|", "/").trim();
    }

    // ...or a line where pressing Enter keeps the current value
    public String readLine(String prompt, String currentValue) {
        String value = readLine(prompt + " [" + currentValue + "]");
        return value.isEmpty() ? currentValue : value;
    }

    public String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field can't be empty.");
        }
    }

    // overloaded: any whole number...
    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // ...or a whole number in a range
    public int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) return value;
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt));
                if (value >= min && value <= max) return value;
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt + " (yyyy-mm-dd)"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Example: 2027-05-15");
            }
        }
    }

    public String readTime(String prompt) {
        while (true) {
            String value = readLine(prompt + " (hh:mm)");
            if (value.matches("([01]\\d|2[0-3]):[0-5]\\d")) return value;
            System.out.println("Invalid time. Example: 14:30");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String value = readLine(prompt + " (y/n)").toLowerCase();
            if (value.equals("y") || value.equals("yes")) return true;
            if (value.equals("n") || value.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }

    // comma separated list, for example "Java, Python, SQL"
    public String[] readList(String prompt) {
        return FileManager.splitList(readLine(prompt + " (separate with commas)"));
    }
}
