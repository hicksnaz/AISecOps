package aisecops;

import java.time.LocalDate;

/**
 * An AI model the organization uses. LanguageModel and PredictiveModel extend this class.
 * Each type works out its own extra risk, so calculateRiskScore() gives a different result per type.
 */
public abstract class AIAsset {
    public static final String TESTING = "Testing";
    public static final String ACTIVE = "Active";
    public static final String QUARANTINED = "Quarantined";
    public static final String RETIRED = "Retired";

    // how sensitive the data the model can see is, lowest to highest
    public static final String[] SENSITIVITY = {"Public", "Internal", "Confidential", "Restricted"};

    private int id;
    private String name;
    private int ownerId;
    private String description;
    private String version;
    private String dataSensitivity;
    private String status;
    private LocalDate deployedDate;   // null until the model first goes live

    public AIAsset(int id, String name, int ownerId, String description, String version,
                   String dataSensitivity, String status, LocalDate deployedDate) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.description = description;
        this.version = version;
        setDataSensitivity(dataSensitivity);
        this.status = status;
        this.deployedDate = deployedDate;
    }

    // "LLM" or "Predictive"
    public abstract String getType();

    // details only the subclass knows about
    public abstract String getExtraDetails();

    // risk points that come from the kind of model it is
    protected abstract int extraRisk();

    public abstract String toFileString();

    protected String baseFileString() {
        return id + "|" + name + "|" + ownerId + "|" + description + "|" + version + "|" + dataSensitivity
                + "|" + status + "|" + (deployedDate == null ? "" : deployedDate);
    }

    // overloaded: risk from the model itself...
    public int calculateRiskScore() {
        int score = sensitivityLevel() * 15 + extraRisk();
        return Math.min(score, 100);
    }

    // ...or including how many incidents are still open on it (10 points each)
    public int calculateRiskScore(int openIncidents) {
        return Math.min(calculateRiskScore() + openIncidents * 10, 100);
    }

    public static String riskLevel(int score) {
        if (score >= 75) return "Critical";
        if (score >= 50) return "High";
        if (score >= 25) return "Medium";
        return "Low";
    }

    public int sensitivityLevel() {
        for (int i = 0; i < SENSITIVITY.length; i++) {
            if (SENSITIVITY[i].equals(dataSensitivity)) return i;
        }
        return 0;
    }

    public void displayDetails(String ownerName, int openIncidents) {
        int score = calculateRiskScore(openIncidents);
        System.out.println(getType() + " model #" + id + ": " + name + " (version " + version + ")");
        System.out.println("  Owner          : " + ownerName);
        System.out.println("  Description    : " + description);
        System.out.println("  Data           : " + dataSensitivity);
        System.out.println("  Status         : " + status);
        System.out.println("  Deployed       : " + (deployedDate == null ? "not yet" : deployedDate.toString()));
        System.out.println("  " + getExtraDetails());
        System.out.println("  Open incidents : " + openIncidents);
        System.out.println("  Risk score     : " + score + " / 100 (" + riskLevel(score) + ")");
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getOwnerId() { return ownerId; }
    public String getDescription() { return description; }
    public String getVersion() { return version; }
    public String getDataSensitivity() { return dataSensitivity; }
    public String getStatus() { return status; }
    public LocalDate getDeployedDate() { return deployedDate; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setVersion(String version) { this.version = version; }
    public void setStatus(String status) { this.status = status; }
    public void setDeployedDate(LocalDate deployedDate) { this.deployedDate = deployedDate; }

    public void setDataSensitivity(String value) {
        for (String s : SENSITIVITY) {
            if (s.equalsIgnoreCase(value)) {
                this.dataSensitivity = s;
                return;
            }
        }
        throw new IllegalArgumentException("data sensitivity must be Public, Internal, Confidential or Restricted");
    }
}
