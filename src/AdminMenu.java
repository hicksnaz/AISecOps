package aisecops;

public class AdminMenu extends Menu {
    private Admin admin;

    public AdminMenu(SecOpsSystem system, InputHelper input, Admin admin) {
        super(system, input);
        this.admin = admin;
    }

    @Override
    protected String getTitle() {
        return "Administrator Menu (" + admin.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "List all users",
            "Add a security manager",
            "Add an analyst",
            "Add an administrator",
            "Reset a user's password",
            "System summary"
        };
    }

    @Override
    protected void handleChoice(int choice) throws SecOpsException {
        switch (choice) {
            case 1:
                System.out.printf("%-5s %-20s %-12s %s%n", "ID", "Name", "Role", "Email");
                // users is an array of Person, but each one prints its own role (polymorphism)
                for (Person p : system.getUsers()) {
                    System.out.println(p);
                }
                break;
            case 2: {
                SecurityManager m = system.addManager(input.readRequired("Name"), input.readRequired("Email"),
                        input.readRequired("Username"), input.readRequired("Password"), input.readLine("Team"));
                System.out.println("Manager account #" + m.getId() + " created.");
                break;
            }
            case 3: {
                Analyst a = system.addAnalyst(input.readRequired("Name"), input.readRequired("Email"),
                        input.readRequired("Username"), input.readRequired("Password"));
                System.out.println("Analyst account #" + a.getId() + " created. They can add their specialties after logging in.");
                break;
            }
            case 4: {
                Admin a = system.addAdmin(input.readRequired("Name"), input.readRequired("Email"),
                        input.readRequired("Username"), input.readRequired("Password"));
                System.out.println("Admin account #" + a.getId() + " created.");
                break;
            }
            case 5:
                system.resetPassword(input.readInt("User ID"), input.readRequired("New password"));
                System.out.println("Password reset.");
                break;
            case 6:
                System.out.println("Users          : " + system.getUsers().length + " (" + system.getAnalysts().length
                        + " analysts, " + system.getOwners().length + " model owners)");
                System.out.println("AI models      : " + system.getAssets().length);
                System.out.println("Threats        : " + system.getThreats().length);
                System.out.println("Incidents      : " + system.getIncidents().length + " (" + system.getOpenIncidents().length + " open)");
                System.out.println("Assessments    : " + system.getAssessments().length);
                System.out.println("Trainings      : " + system.getTrainings().length);
                System.out.println("Registrations  : " + system.getRegistrations().length);
                break;
        }
    }
}
