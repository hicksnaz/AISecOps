package aisecops;

/**
 * Menu for AI security analysts.
 */
public class AnalystMenu extends Menu {
    private Analyst analyst;

    public AnalystMenu(SecOpsSystem system, InputHelper input, Analyst analyst) {
        super(system, input);
        this.analyst = analyst;
    }

    @Override
    protected String getTitle() {
        return "Analyst Menu (" + analyst.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View my profile",
            "Edit my specialties and certifications",
            "My assigned incidents",
            "View an incident's history",
            "Update an incident's status",
            "Report an incident found while monitoring",
            "My assessments",
            "Record an assessment result",
            "Threat catalog",
            "View upcoming trainings",
            "Register for a training",
            "Cancel a training registration",
            "My trainings"
        };
    }

    @Override
    protected void handleChoice(int choice) throws SecOpsException {
        switch (choice) {
            case 1:
                analyst.displayProfile();
                System.out.println("Open cases    : " + system.countOpenCases(analyst.getId()));
                break;
            case 2: editProfile(); break;
            case 3: printIncidents(system.getIncidentsForAnalyst(analyst.getId())); break;
            case 4: viewHistory(); break;
            case 5: updateStatus(); break;
            case 6: reportIncident(); break;
            case 7: printAssessments(system.getAssessmentsForAnalyst(analyst.getId())); break;
            case 8: recordAssessment(); break;
            case 9: threatCatalog(); break;
            case 10: printTrainings(system.getUpcomingTrainings()); break;
            case 11: registerForTraining(analyst); break;
            case 12: cancelTraining(analyst); break;
            case 13: printMyTrainings(analyst); break;
        }
    }

    private void editProfile() {
        System.out.println("Press Enter to keep the current value.");
        analyst.setName(input.readLine("Name", analyst.getName()));
        analyst.setEmail(input.readLine("Email", analyst.getEmail()));
        analyst.setSpecialties(FileManager.splitList(input.readLine("Specialties, comma separated",
                FileManager.joinList(analyst.getSpecialties()))));
        analyst.setCertifications(FileManager.splitList(input.readLine("Certifications, comma separated",
                FileManager.joinList(analyst.getCertifications()))));
        try {
            analyst.setYearsExperience(Integer.parseInt(input.readLine("Years of experience",
                    String.valueOf(analyst.getYearsExperience()))));
        } catch (NumberFormatException e) {
            System.out.println("Years of experience not changed - that was not a number.");
        }
        System.out.println("Profile saved.");
    }

    private void viewHistory() throws SecOpsException {
        int id = input.readInt("Incident ID");
        Incident i = system.findIncident(id);
        // analysts only see incidents assigned to them
        if (i == null || i.getAnalystId() != analyst.getId()) {
            throw new SecOpsException("You don't have an incident with ID " + id);
        }
        printIncidentHistory(i);
        Threat t = system.findThreat(i.getThreatId());
        System.out.println("  Suggested mitigation: " + t.getMitigation());
    }

    private void updateStatus() throws SecOpsException {
        int id = input.readInt("Incident ID");
        // the analyst can move it forward but not close it - closing is the manager's job
        String[] choices = {Incident.INVESTIGATING, Incident.CONTAINED, Incident.RESOLVED};
        for (int i = 0; i < choices.length; i++) {
            System.out.println((i + 1) + ". " + choices[i]);
        }
        String status = choices[input.readInt("New status", 1, choices.length) - 1];
        String note = input.readLine("Note (what you found or did)");
        system.updateIncidentStatus(analyst, id, status, note);
        System.out.println("Incident #" + id + " is now " + status + ".");
    }

    private void reportIncident() throws SecOpsException {
        printAssets(system.getAssets());
        int assetId = input.readInt("AI model ID");
        AIAsset a = system.findAsset(assetId);
        if (a == null) throw new SecOpsException("No AI model with ID " + assetId);
        printThreats(system.getThreatsFor(a));
        int threatId = input.readInt("Threat ID");
        String severity = readSeverity();
        String description = input.readRequired("What did you find?");
        Incident inc = system.reportIncident(analyst, assetId, threatId, severity, description);
        System.out.println("Incident #" + inc.getId() + " reported.");
    }

    private void recordAssessment() throws SecOpsException {
        printAssessments(system.getAssessmentsForAnalyst(analyst.getId()));
        int id = input.readInt("Assessment ID");
        boolean passed = input.readYesNo("Did the model pass?");
        String findings = input.readRequired("Findings");
        system.recordAssessment(analyst, id, passed, findings);
        System.out.println("Assessment #" + id + " recorded as " + (passed ? "Pass." : "Fail."));
    }

    private void threatCatalog() {
        printThreats(system.getThreats());
        if (input.readYesNo("See the details and mitigation for one?")) {
            Threat t = system.findThreat(input.readInt("Threat ID"));
            if (t == null) {
                System.out.println("No threat with that ID.");
            } else {
                t.displayDetails();
            }
        }
    }
}
