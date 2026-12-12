package aisecops;

/**
 * One entry in the AI threat catalog, based on the OWASP Top 10 for LLM Applications 2025
 * and the OWASP Machine Learning Security Top 10.
 */
public class Threat {
    private int id;
    private String code;          // e.g. LLM01
    private String name;
    private String category;      // used to match analysts' specialties
    private String appliesTo;     // LLM, Predictive or All
    private String severity;      // typical severity
    private String description;
    private String mitigation;

    public Threat(int id, String code, String name, String category, String appliesTo,
                  String severity, String description, String mitigation) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.appliesTo = appliesTo;
        this.severity = severity;
        this.description = description;
        this.mitigation = mitigation;
    }

    public boolean appliesTo(AIAsset asset) {
        return appliesTo.equalsIgnoreCase("All") || appliesTo.equalsIgnoreCase(asset.getType());
    }

    public void displayDetails() {
        System.out.println(code + " - " + name + " (threat #" + id + ")");
        System.out.println("  Category   : " + category);
        System.out.println("  Applies to : " + appliesTo + " models");
        System.out.println("  Severity   : " + severity);
        System.out.println("  What it is : " + description);
        System.out.println("  Mitigation : " + mitigation);
    }

    public String toFileString() {
        return id + "|" + code + "|" + name + "|" + category + "|" + appliesTo + "|" + severity
                + "|" + description + "|" + mitigation;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-6s %-34s %-22s %-11s %s", id, code, name, category, appliesTo, severity);
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getAppliesTo() { return appliesTo; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public String getMitigation() { return mitigation; }
}
