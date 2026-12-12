package aisecops;

import java.time.LocalDate;

/**
 * Menu for the AI security operations manager.
 */
public class ManagerMenu extends Menu {
    private SecurityManager manager;

    public ManagerMenu(SecOpsSystem system, InputHelper input, SecurityManager manager) {
        super(system, input);
        this.manager = manager;
    }

    @Override
    protected String getTitle() {
        return "Security Manager Menu (" + manager.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "AI model inventory",
            "Threat catalog",
            "Incidents",
            "Security assessments",
            "Training",
            "Reports"
        };
    }

    @Override
    protected void handleChoice(int choice) throws SecOpsException {
        switch (choice) {
            case 1: modelMenu(); break;
            case 2: threatMenu(); break;
            case 3: incidentMenu(); break;
            case 4: assessmentMenu(); break;
            case 5: trainingMenu(); break;
            case 6: reportMenu(); break;
        }
    }

    // prints a small sub-menu and returns the choice (0 = back)
    private int subMenu(String title, String... options) {
        System.out.println("--- " + title + " ---");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println("0. Back");
        return input.readInt("Choose", 0, options.length);
    }

    // ===================== AI models =====================

    private void modelMenu() throws SecOpsException {
        int choice = subMenu("AI Model Inventory", "List all AI models", "Search AI models", "View a model",
                "Quarantine or release a model", "High-risk models (score 50+)");
        if (choice == 1) {
            printAssets(system.getAssets());
        } else if (choice == 2) {
            System.out.println("1. Language models  2. Predictive models  3. Both");
            int t = input.readInt("Type", 1, 3);
            String keyword = input.readLine("Keyword (Enter for any)");
            printAssets(t == 3 ? system.searchAssets(keyword) : system.searchAssets(keyword, t == 1 ? "LLM" : "Predictive"));
        } else if (choice == 3) {
            AIAsset a = system.findAsset(input.readInt("AI model ID"));
            if (a == null) throw new SecOpsException("No AI model with that ID.");
            a.displayDetails(system.getUserName(a.getOwnerId()), system.countOpenIncidents(a.getId()));
            System.out.println("Assessments:");
            printAssessments(system.getAssessmentsForAsset(a.getId()));
        } else if (choice == 4) {
            AIAsset a = system.findAsset(input.readInt("AI model ID"));
            if (a == null) throw new SecOpsException("No AI model with that ID.");
            System.out.println("Current status: " + a.getStatus());
            System.out.println("1. Quarantine   2. Release to Testing   3. Release to Active   4. Retire");
            int c = input.readInt("New status", 1, 4);
            String status = c == 1 ? AIAsset.QUARANTINED : c == 2 ? AIAsset.TESTING : c == 3 ? AIAsset.ACTIVE : AIAsset.RETIRED;
            system.changeAssetStatus(manager, a.getId(), status);
            System.out.println(a.getName() + " is now " + status + ".");
        } else if (choice == 5) {
            printAssets(system.searchAssets("", "", 50));
        }
    }

    // ===================== threats =====================

    private void threatMenu() throws SecOpsException {
        int choice = subMenu("Threat Catalog", "List threats", "View a threat", "Add a threat");
        if (choice == 1) {
            printThreats(system.getThreats());
        } else if (choice == 2) {
            Threat t = system.findThreat(input.readInt("Threat ID"));
            if (t == null) throw new SecOpsException("No threat with that ID.");
            t.displayDetails();
        } else if (choice == 3) {
            String code = input.readRequired("Code (e.g. LLM11)");
            String name = input.readRequired("Name");
            String category = input.readRequired("Category (e.g. Data Leakage)");
            System.out.println("1. LLM   2. Predictive   3. All");
            int ap = input.readInt("Applies to", 1, 3);
            String appliesTo = ap == 1 ? "LLM" : ap == 2 ? "Predictive" : "All";
            String severity = readSeverity();
            String description = input.readRequired("Description");
            String mitigation = input.readRequired("Mitigation");
            Threat t = new Threat(system.nextThreatId(), code, name, category, appliesTo, severity, description, mitigation);
            system.addThreat(t);
            System.out.println("Threat #" + t.getId() + " added.");
        }
    }

    // ===================== incidents =====================

    private void incidentMenu() throws SecOpsException {
        int choice = subMenu("Incidents", "Open incidents", "All incidents", "View an incident's history",
                "Assign an analyst (with suggestions)", "Update or close an incident");
        if (choice == 1) {
            printIncidents(system.getOpenIncidents());
        } else if (choice == 2) {
            printIncidents(system.getIncidents());
        } else if (choice == 3) {
            Incident i = system.findIncident(input.readInt("Incident ID"));
            if (i == null) throw new SecOpsException("No incident with that ID.");
            printIncidentHistory(i);
        } else if (choice == 4) {
            assignAnalyst();
        } else if (choice == 5) {
            int id = input.readInt("Incident ID");
            String[] statuses = {Incident.INVESTIGATING, Incident.CONTAINED, Incident.RESOLVED, Incident.CLOSED};
            for (int i = 0; i < statuses.length; i++) {
                System.out.println((i + 1) + ". " + statuses[i]);
            }
            String status = statuses[input.readInt("New status", 1, statuses.length) - 1];
            system.updateIncidentStatus(manager, id, status, input.readLine("Note"));
            System.out.println("Incident #" + id + " is now " + status + ".");
        }
    }

    private void assignAnalyst() throws SecOpsException {
        Incident inc = system.findIncident(input.readInt("Incident ID"));
        if (inc == null) throw new SecOpsException("No incident with that ID.");
        Threat t = system.findThreat(inc.getThreatId());
        System.out.println("Threat: " + t.getCode() + " " + t.getName() + " (" + t.getCategory() + "), model type: "
                + system.findAsset(inc.getAssetId()).getType());
        Analyst[] suggested = system.suggestAnalysts(inc);
        if (suggested.length == 0) {
            System.out.println("Every analyst is at their case limit.");
            return;
        }
        System.out.println("Suggested analysts (best match first):");
        for (Analyst a : suggested) {
            System.out.println("Score " + system.calculateMatchScore(a, inc) + "  open cases "
                    + system.countOpenCases(a.getId()) + "/" + a.getMaxCases() + "  " + a);
        }
        int analystId = input.readInt("Analyst ID");
        system.assignIncident(inc.getId(), analystId);
        System.out.println("Incident #" + inc.getId() + " assigned to " + system.getUserName(analystId) + ".");
    }

    // ===================== assessments =====================

    private void assessmentMenu() throws SecOpsException {
        int choice = subMenu("Security Assessments", "List all assessments", "Schedule a requested assessment", "Cancel an assessment");
        if (choice == 1) {
            printAssessments(system.getAssessments());
        } else if (choice == 2) {
            int id = input.readInt("Assessment ID");
            for (Analyst a : system.getAnalysts()) {
                System.out.println("  " + a);
            }
            int analystId = input.readInt("Analyst ID");
            LocalDate date = input.readDate("Date");
            system.scheduleAssessment(id, analystId, date);
            System.out.println("Assessment #" + id + " scheduled with " + system.getUserName(analystId) + " on " + date + ".");
        } else if (choice == 3) {
            system.cancelAssessment(input.readInt("Assessment ID"));
            System.out.println("Assessment cancelled.");
        }
    }

    // ===================== training =====================

    private void trainingMenu() throws SecOpsException {
        int choice = subMenu("Training", "List all trainings", "Create a workshop", "Create a tabletop exercise",
                "View a training and who registered", "Record attendance", "Mark a training completed",
                "Cancel a training", "Change capacity");
        switch (choice) {
            case 1: printTrainings(system.getTrainings()); break;
            case 2:
            case 3: createTraining(choice == 2); break;
            case 4: {
                SecurityTraining t = system.findTraining(input.readInt("Training ID"));
                if (t == null) throw new SecOpsException("No training with that ID.");
                t.displayDetails();
                System.out.println("Registered: " + system.countRegistrations(t.getId()) + " of " + t.getCapacity());
                for (TrainingRegistration r : system.getRegistrationsForTraining(t.getId())) {
                    System.out.printf("   %-5d %-22s %s%n", r.getUserId(), system.getUserName(r.getUserId()), r.getStatus());
                }
                break;
            }
            case 5: {
                int id = input.readInt("Training ID");
                if (system.findTraining(id) == null) throw new SecOpsException("No training with that ID.");
                for (TrainingRegistration r : system.getRegistrationsForTraining(id)) {
                    if (r.isActive()) {
                        boolean attended = input.readYesNo("Did " + system.getUserName(r.getUserId()) + " attend?");
                        system.markAttendance(id, r.getUserId(), attended);
                    }
                }
                System.out.println("Attendance saved.");
                break;
            }
            case 6:
                system.completeTraining(input.readInt("Training ID"));
                System.out.println("Training completed. People without attendance were marked as no-shows.");
                break;
            case 7:
                system.cancelTraining(input.readInt("Training ID"));
                System.out.println("Training cancelled.");
                break;
            case 8: {
                int id = input.readInt("Training ID");
                system.changeCapacity(id, input.readInt("New capacity", 1, 1000));
                System.out.println("Capacity changed.");
                break;
            }
            default: break;
        }
    }

    private void createTraining(boolean workshop) throws SecOpsException {
        String title = input.readRequired("Title");
        LocalDate date = input.readDate("Date");
        if (!date.isAfter(LocalDate.now())) throw new SecOpsException("The training date must be in the future.");
        String time = input.readTime("Start time");
        String location = input.readRequired("Location");
        int capacity = input.readInt("Capacity", 1, 1000);
        String description = input.readLine("Description");
        SecurityTraining t;
        if (workshop) {
            t = new Workshop(system.nextTrainingId(), title, date, time, location, capacity, SecurityTraining.SCHEDULED,
                    description, input.readRequired("Presenter"), input.readRequired("Topic"));
        } else {
            String scenario = input.readRequired("Scenario (what happens in the exercise)");
            printThreats(system.getThreats());
            int threatId = input.readInt("Threat the scenario is about (ID)");
            if (system.findThreat(threatId) == null) throw new SecOpsException("No threat with that ID.");
            t = new TabletopExercise(system.nextTrainingId(), title, date, time, location, capacity,
                    SecurityTraining.SCHEDULED, description, scenario, threatId);
        }
        system.addTraining(t);
        System.out.println(t.getTrainingType() + " #" + t.getId() + " created.");
    }

    // ===================== reports =====================

    private void reportMenu() {
        int choice = subMenu("Reports", "Incident summary", "Analyst workload", "AI model risk report", "Training participation");
        if (choice == 1) {
            System.out.println("Incidents by status:");
            for (String status : Incident.STATUS_ORDER) {
                int n = 0;
                for (Incident i : system.getIncidents()) if (i.getStatus().equals(status)) n++;
                System.out.printf("   %-14s %d%n", status, n);
            }
            System.out.println("Open incidents by severity:");
            for (String sev : Incident.SEVERITIES) {
                int n = 0;
                for (Incident i : system.getOpenIncidents()) if (i.getSeverity().equals(sev)) n++;
                System.out.printf("   %-14s %d%n", sev, n);
            }
            int unassigned = 0;
            for (Incident i : system.getOpenIncidents()) if (i.getAnalystId() == 0) unassigned++;
            System.out.println("Open and not assigned yet: " + unassigned);
        } else if (choice == 2) {
            System.out.printf("%-6s %-20s %-11s %-11s %s%n", "ID", "Analyst", "Open cases", "Limit", "Assessments scheduled");
            for (Analyst a : system.getAnalysts()) {
                int scheduled = 0;
                for (Assessment as : system.getAssessmentsForAnalyst(a.getId())) {
                    if (as.getStatus().equals(Assessment.SCHEDULED)) scheduled++;
                }
                System.out.printf("%-6d %-20s %-11d %-11d %d%n", a.getId(), a.getName(), system.countOpenCases(a.getId()),
                        a.getMaxCases(), scheduled);
            }
        } else if (choice == 3) {
            for (String level : new String[] {"Critical", "High", "Medium", "Low"}) {
                System.out.println(level + ":");
                for (AIAsset a : system.getAssets()) {
                    int score = system.riskScore(a);
                    if (AIAsset.riskLevel(score).equals(level)) {
                        System.out.printf("   %-4d %-32s %-11s score %d%n", a.getId(), a.getName(), a.getStatus(), score);
                    }
                }
            }
        } else if (choice == 4) {
            System.out.printf("%-6s %-20s %-12s %10s %9s %9s%n", "ID", "Name", "Role", "Registered", "Attended", "No-shows");
            for (Person p : system.getUsers()) {
                if (!(p instanceof Analyst) && !(p instanceof ModelOwner)) continue;
                int regs = 0, attended = 0, noShows = 0;
                for (TrainingRegistration r : system.getRegistrationsForUser(p.getId())) {
                    if (r.isActive()) regs++;
                    if (r.getStatus().equals(TrainingRegistration.ATTENDED)) attended++;
                    if (r.getStatus().equals(TrainingRegistration.NO_SHOW)) noShows++;
                }
                System.out.printf("%-6d %-20s %-12s %10d %9d %9d%n", p.getId(), p.getName(), p.getRole(), regs, attended, noShows);
            }
        }
    }
}
