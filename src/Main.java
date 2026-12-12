package aisecops;

/**
 * AI Security Operations Management System.
 * Run from the project root folder so the program can find the data folder.
 */
public class Main {

    public static void main(String[] args) {
        // default constructor when no folder is given, parameterized one otherwise
        FileManager files = args.length > 0 ? new FileManager(args[0]) : new FileManager();
        SecOpsSystem system = new SecOpsSystem(files);
        InputHelper input = new InputHelper();

        System.out.println("AI Security Operations Management System - Bowie State University");
        System.out.println("Loading records...");
        system.loadData();
        System.out.println("Loaded " + system.getUsers().length + " users, " + system.getAssets().length
                + " AI models, " + system.getThreats().length + " threats, " + system.getIncidents().length + " incidents.");

        while (true) {
            System.out.println();
            System.out.println("========== Main Menu ==========");
            System.out.println("1. Login");
            System.out.println("2. Register as a model owner");
            System.out.println("0. Exit");
            int choice = input.readInt("Choose an option", 0, 2);

            if (choice == 0) {
                system.saveData();
                System.out.println("Goodbye!");
                break;
            }
            try {
                if (choice == 1) {
                    login(system, input);
                } else {
                    ModelOwner o = system.registerModelOwner(input.readRequired("Full name"), input.readRequired("Email"),
                            input.readRequired("Username"), input.readRequired("Password (at least 6 characters)"));
                    system.saveData();
                    System.out.println("Account created (ID " + o.getId() + "). Log in to register your AI models.");
                }
            } catch (SecOpsException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // three tries to get the password right
    private static void login(SecOpsSystem system, InputHelper input) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = input.readRequired("Username");
            String password = input.readRequired("Password");
            Person user = system.login(username, password);
            if (user != null) {
                System.out.println("Welcome, " + user.getName() + " (" + user.getRole() + ")!");
                createMenu(system, input, user).run();
                return;
            }
            System.out.println("Wrong username or password. (" + (3 - attempt) + " tries left)");
        }
        System.out.println("Too many failed attempts.");
    }

    // picks the right menu for the type of user; every menu is used the same way through run()
    private static Menu createMenu(SecOpsSystem system, InputHelper input, Person user) {
        if (user instanceof ModelOwner) {
            return new OwnerMenu(system, input, (ModelOwner) user);
        } else if (user instanceof Analyst) {
            return new AnalystMenu(system, input, (Analyst) user);
        } else if (user instanceof SecurityManager) {
            return new ManagerMenu(system, input, (SecurityManager) user);
        } else {
            return new AdminMenu(system, input, (Admin) user);
        }
    }
}
