package aisecops;

/**
 * Base class for the four role menus. run() is the same for every menu,
 * but each subclass supplies its own title, options and actions.
 */
public abstract class Menu {
    protected SecOpsSystem system;
    protected InputHelper input;

    public Menu(SecOpsSystem system, InputHelper input) {
        this.system = system;
        this.input = input;
    }

    protected abstract String getTitle();

    protected abstract String[] getOptions();

    protected abstract void handleChoice(int choice) throws SecOpsException;

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("========== " + getTitle() + " ==========");
            String[] options = getOptions();
            for (int i = 0; i < options.length; i++) {
                System.out.println((i + 1) + ". " + options[i]);
            }
            System.out.println("0. Logout");
            int choice = input.readInt("Choose an option", 0, options.length);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            try {
                handleChoice(choice);
                system.saveData();
            } catch (SecOpsException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ===================== shared printing methods =====================

    protected void printAssets(AIAsset[] list) {
        if (list.length == 0) {
            System.out.println("No AI models found.");
            return;
        }
        System.out.printf("%-4s %-11s %-32s %-13s %-12s %s%n", "ID", "Type", "Name", "Data", "Status", "Risk");
        for (AIAsset a : list) {
            // getType() and the risk score are worked out differently for each kind of model (polymorphism)
            int score = system.riskScore(a);
            System.out.printf("%-4d %-11s %-32s %-13s %-12s %d (%s)%n", a.getId(), a.getType(), a.getName(),
                    a.getDataSensitivity(), a.getStatus(), score, AIAsset.riskLevel(score));
        }
    }

    protected void printThreats(Threat[] list) {
        if (list.length == 0) {
            System.out.println("No threats in the catalog.");
            return;
        }
        System.out.printf("%-4s %-6s %-34s %-22s %-11s %s%n", "ID", "Code", "Name", "Category", "Applies to", "Severity");
        for (Threat t : list) {
            System.out.println(t);
        }
    }

    protected void printIncidents(Incident[] list) {
        if (list.length == 0) {
            System.out.println("No incidents.");
            return;
        }
        System.out.printf("%-4s %-28s %-6s %-9s %-14s %-11s %s%n", "ID", "AI model", "Threat", "Severity", "Status", "Reported", "Analyst");
        for (Incident i : list) {
            Threat t = system.findThreat(i.getThreatId());
            System.out.printf("%-4d %-28s %-6s %-9s %-14s %-11s %s%n", i.getId(), system.getAssetName(i.getAssetId()),
                    t.getCode(), i.getSeverity(), i.getStatus(), i.getDateReported(), system.getUserName(i.getAnalystId()));
        }
    }

    protected void printIncidentHistory(Incident i) {
        System.out.println("Incident #" + i.getId() + ": " + system.getAssetName(i.getAssetId()) + " - "
                + system.getThreatLabel(i.getThreatId()));
        System.out.println("  Severity   : " + i.getSeverity());
        System.out.println("  Status     : " + i.getStatus());
        System.out.println("  Reported by: " + system.getUserName(i.getReportedBy()) + " on " + i.getDateReported());
        System.out.println("  Analyst    : " + system.getUserName(i.getAnalystId()));
        System.out.println("  What happened: " + i.getDescription());
        System.out.println("  History:");
        for (String entry : i.getHistoryEntries()) {
            System.out.println("     " + entry);
        }
    }

    protected void printAssessments(Assessment[] list) {
        if (list.length == 0) {
            System.out.println("No assessments.");
            return;
        }
        for (Assessment a : list) {
            System.out.printf("#%d  %-28s focus: %-30s %s%n", a.getId(), system.getAssetName(a.getAssetId()),
                    system.getThreatLabel(a.getThreatId()), a.getStatus());
            System.out.println("      Analyst: " + system.getUserName(a.getAnalystId())
                    + "   Date: " + (a.getDate() == null ? "not set" : a.getDate().toString()) + "   Result: " + a.getResult());
            if (!a.getFindings().isEmpty()) {
                System.out.println("      Notes  : " + a.getFindings());
            }
        }
    }

    protected void printTrainings(SecurityTraining[] list) {
        if (list.length == 0) {
            System.out.println("No trainings.");
            return;
        }
        System.out.printf("%-4s %-9s %-40s %-11s %-6s %-10s %s%n", "ID", "Type", "Title", "Date", "Time", "Status", "Seats");
        for (SecurityTraining t : list) {
            // getTrainingType() is different for workshops and exercises (polymorphism)
            System.out.printf("%-4d %-9s %-40s %-11s %-6s %-10s %d/%d%n", t.getId(), t.getTrainingType(), t.getTitle(),
                    t.getDate(), t.getTime(), t.getStatus(), system.countRegistrations(t.getId()), t.getCapacity());
        }
    }

    protected void printMyTrainings(Person p) {
        TrainingRegistration[] regs = system.getRegistrationsForUser(p.getId());
        if (regs.length == 0) {
            System.out.println("You haven't registered for any trainings.");
            return;
        }
        for (TrainingRegistration r : regs) {
            SecurityTraining t = system.findTraining(r.getTrainingId());
            System.out.printf("Training #%d  %-40s %s  %s%n", t.getId(), t.getTitle(), t.getDate(), r.getStatus());
        }
    }

    // the training options every staff role shares
    protected void registerForTraining(Person p) throws SecOpsException {
        int id = input.readInt("Training ID");
        system.registerForTraining(p, id);
        SecurityTraining t = system.findTraining(id);
        System.out.println("You are registered for \"" + t.getTitle() + "\" on " + t.getDate() + ".");
    }

    protected void cancelTraining(Person p) throws SecOpsException {
        system.cancelRegistration(p, input.readInt("Training ID"));
        System.out.println("Registration cancelled. Your seat is now free for someone else.");
    }

    // shows the severities as a numbered list and returns the one picked
    protected String readSeverity() {
        String[] sev = Incident.SEVERITIES;
        for (int i = 0; i < sev.length; i++) {
            System.out.println((i + 1) + ". " + sev[i]);
        }
        return sev[input.readInt("Severity", 1, sev.length) - 1];
    }
}
