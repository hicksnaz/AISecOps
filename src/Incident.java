package aisecops;

import java.time.LocalDate;

/**
 * A security incident on an AI model, like a successful prompt injection or a data leak.
 * The history field keeps every status change, e.g. "Open 2026-11-02;Investigating 2026-11-03 (note)".
 */
public class Incident {
    public static final String OPEN = "Open";
    public static final String INVESTIGATING = "Investigating";
    public static final String CONTAINED = "Contained";
    public static final String RESOLVED = "Resolved";
    public static final String CLOSED = "Closed";

    // the order an incident moves through
    public static final String[] STATUS_ORDER = {OPEN, INVESTIGATING, CONTAINED, RESOLVED, CLOSED};
    public static final String[] SEVERITIES = {"Low", "Medium", "High", "Critical"};

    private int id;
    private int assetId;
    private int threatId;
    private int reportedBy;
    private LocalDate dateReported;
    private String severity;
    private String status;
    private int analystId;        // 0 = not assigned yet
    private String description;
    private String history;

    // new incident
    public Incident(int id, int assetId, int threatId, int reportedBy, String severity, String description) {
        this(id, assetId, threatId, reportedBy, LocalDate.now(), severity, OPEN, 0, description,
                OPEN + " " + LocalDate.now());
    }

    // incident loaded from the file
    public Incident(int id, int assetId, int threatId, int reportedBy, LocalDate dateReported, String severity,
                    String status, int analystId, String description, String history) {
        this.id = id;
        this.assetId = assetId;
        this.threatId = threatId;
        this.reportedBy = reportedBy;
        this.dateReported = dateReported;
        this.severity = severity;
        this.status = status;
        this.analystId = analystId;
        this.description = description;
        this.history = history;
    }

    public void changeStatus(String newStatus, String note) {
        status = newStatus;
        String entry = newStatus + " " + LocalDate.now();
        if (note != null && !note.trim().isEmpty()) {
            entry += " (" + note.replace(";", ",").trim() + ")";
        }
        history = history + ";" + entry;
    }

    public void assignTo(int analystId, String analystName) {
        this.analystId = analystId;
        history = history + ";Assigned to " + analystName + " " + LocalDate.now();
    }

    // Resolved and Closed incidents no longer count as open
    public boolean isOpen() {
        return !status.equals(RESOLVED) && !status.equals(CLOSED);
    }

    public boolean isHighSeverity() {
        return severity.equals("High") || severity.equals("Critical");
    }

    public static int statusIndex(String status) {
        for (int i = 0; i < STATUS_ORDER.length; i++) {
            if (STATUS_ORDER[i].equals(status)) return i;
        }
        return -1;
    }

    public String[] getHistoryEntries() {
        return history.split(";");
    }

    public String toFileString() {
        return id + "|" + assetId + "|" + threatId + "|" + reportedBy + "|" + dateReported + "|" + severity
                + "|" + status + "|" + analystId + "|" + description + "|" + history;
    }

    public int getId() { return id; }
    public int getAssetId() { return assetId; }
    public int getThreatId() { return threatId; }
    public int getReportedBy() { return reportedBy; }
    public LocalDate getDateReported() { return dateReported; }
    public String getSeverity() { return severity; }
    public String getStatus() { return status; }
    public int getAnalystId() { return analystId; }
    public String getDescription() { return description; }
    public String getHistory() { return history; }
}
