package aisecops;

/**
 * Menu for model owners: the people who build and run AI models.
 */
public class OwnerMenu extends Menu {
    private ModelOwner owner;

    public OwnerMenu(SecOpsSystem system, InputHelper input, ModelOwner owner) {
        super(system, input);
        this.owner = owner;
    }

    @Override
    protected String getTitle() {
        return "Model Owner Menu (" + owner.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View my profile",
            "Edit my profile",
            "Register a new AI model",
            "My AI models and risk scores",
            "View a model's details",
            "Deploy, pause or retire a model",
            "Threats that apply to a model",
            "Report a security incident",
            "Track incidents on my models",
            "Request a security assessment",
            "Assessments on my models",
            "View upcoming trainings",
            "Register for a training",
            "Cancel a training registration",
            "My trainings"
        };
    }

    @Override
    protected void handleChoice(int choice) throws SecOpsException {
        switch (choice) {
            case 1: owner.displayProfile(); break;
            case 2: editProfile(); break;
            case 3: registerModel(); break;
            case 4: printAssets(system.getAssetsForOwner(owner.getId())); break;
            case 5: viewModel(); break;
            case 6: changeStatus(); break;
            case 7: showThreats(); break;
            case 8: reportIncident(); break;
            case 9: trackIncidents(); break;
            case 10: requestAssessment(); break;
            case 11:
                for (AIAsset a : system.getAssetsForOwner(owner.getId())) {
                    printAssessments(system.getAssessmentsForAsset(a.getId()));
                }
                break;
            case 12: printTrainings(system.getUpcomingTrainings()); break;
            case 13: registerForTraining(owner); break;
            case 14: cancelTraining(owner); break;
            case 15: printMyTrainings(owner); break;
        }
    }

    private void editProfile() {
        System.out.println("Press Enter to keep the current value.");
        owner.setName(input.readLine("Name", owner.getName()));
        owner.setEmail(input.readLine("Email", owner.getEmail()));
        owner.setDepartment(input.readLine("Department", owner.getDepartment()));
        owner.setTeam(input.readLine("Team", owner.getTeam()));
        System.out.println("Profile saved.");
    }

    // only returns the model if it belongs to this owner
    private AIAsset readOwnModel() throws SecOpsException {
        int id = input.readInt("AI model ID");
        AIAsset a = system.findAsset(id);
        if (a == null || a.getOwnerId() != owner.getId()) {
            throw new SecOpsException("You don't own an AI model with ID " + id);
        }
        return a;
    }

    private String readSensitivity() {
        String[] levels = AIAsset.SENSITIVITY;
        System.out.println("What is the most sensitive data the model can see?");
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + levels[i]);
        }
        return levels[input.readInt("Data sensitivity", 1, levels.length) - 1];
    }

    private void registerModel() throws SecOpsException {
        System.out.println("1. Language model (chatbot, assistant)   2. Predictive model (classifier, detector)");
        int type = input.readInt("Type", 1, 2);
        String name = input.readRequired("Model name");
        String description = input.readRequired("What does it do?");
        String version = input.readRequired("Version");
        String sensitivity = readSensitivity();

        AIAsset a;
        if (type == 1) {
            String provider = input.readRequired("Provider (e.g. Self-hosted, a vendor name)");
            boolean publicFacing = input.readYesNo("Can people outside the organization use it?");
            boolean tools = input.readYesNo("Can it take actions (send email, run searches, change records)?");
            a = new LanguageModel(system.nextAssetId(), name, owner.getId(), description, version, sensitivity,
                    AIAsset.TESTING, null, provider, publicFacing, tools);
        } else {
            String algorithm = input.readRequired("Algorithm (e.g. Random forest)");
            String source = input.readRequired("Where does the training data come from?");
            boolean external = input.readYesNo("Does the training data include outside sources?");
            a = new PredictiveModel(system.nextAssetId(), name, owner.getId(), description, version, sensitivity,
                    AIAsset.TESTING, null, algorithm, source, external);
        }
        system.registerAsset(owner, a);
        int score = system.riskScore(a);
        System.out.println(a.getType() + " model #" + a.getId() + " registered in Testing. Risk score: " + score
                + " (" + AIAsset.riskLevel(score) + "). Request a security assessment before deploying it.");
    }

    private void viewModel() throws SecOpsException {
        AIAsset a = readOwnModel();
        a.displayDetails(owner.getName(), system.countOpenIncidents(a.getId()));
    }

    private void changeStatus() throws SecOpsException {
        AIAsset a = readOwnModel();
        System.out.println("Current status: " + a.getStatus());
        System.out.println("1. Deploy (Active)   2. Back to Testing   3. Retire");
        int c = input.readInt("New status", 1, 3);
        String status = c == 1 ? AIAsset.ACTIVE : c == 2 ? AIAsset.TESTING : AIAsset.RETIRED;
        system.changeAssetStatus(owner, a.getId(), status);
        System.out.println(a.getName() + " is now " + status + ".");
    }

    private void showThreats() throws SecOpsException {
        AIAsset a = readOwnModel();
        Threat[] list = system.getThreatsFor(a);
        System.out.println(list.length + " threats apply to " + a.getType() + " models like " + a.getName() + ":");
        printThreats(list);
        if (list.length > 0 && input.readYesNo("See the details and mitigation for one?")) {
            Threat t = system.findThreat(input.readInt("Threat ID"));
            if (t != null) t.displayDetails();
        }
    }

    private void reportIncident() throws SecOpsException {
        AIAsset a = readOwnModel();
        printThreats(system.getThreatsFor(a));
        int threatId = input.readInt("Which threat best describes it? Threat ID");
        String severity = readSeverity();
        String description = input.readRequired("What happened?");
        Incident inc = system.reportIncident(owner, a.getId(), threatId, severity, description);
        System.out.println("Incident #" + inc.getId() + " reported. The security team will assign an analyst.");
        if (a.getStatus().equals(AIAsset.QUARANTINED) && severity.equals("Critical")) {
            System.out.println("Because it is Critical, " + a.getName() + " has been quarantined.");
        }
    }

    private void trackIncidents() {
        Incident[] mine = system.getIncidentsForOwner(owner.getId());
        printIncidents(mine);
        if (mine.length > 0 && input.readYesNo("See the history of one incident?")) {
            Incident i = system.findIncident(input.readInt("Incident ID"));
            if (i == null || system.findAsset(i.getAssetId()).getOwnerId() != owner.getId()) {
                System.out.println("That incident is not on one of your models.");
            } else {
                printIncidentHistory(i);
            }
        }
    }

    private void requestAssessment() throws SecOpsException {
        AIAsset a = readOwnModel();
        printThreats(system.getThreatsFor(a));
        int threatId = input.readInt("Threat to focus on (0 for a general review)");
        String reason = input.readLine("Why do you need it? (e.g. before deployment)");
        Assessment as = system.requestAssessment(owner, a.getId(), threatId, reason);
        System.out.println("Assessment #" + as.getId() + " requested. A manager will schedule an analyst.");
    }
}
