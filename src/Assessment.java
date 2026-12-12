package aisecops;

import java.time.LocalDate;

/**
 * A security assessment (red-team test) of an AI model. A model owner requests it,
 * a manager schedules an analyst, and the analyst records whether the model passed.
 */
public class Assessment {
    public static final String REQUESTED = "Requested";
    public static final String SCHEDULED = "Scheduled";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    public static final String PENDING = "Pending";
    public static final String PASS = "Pass";
    public static final String FAIL = "Fail";

    private int id;
    private int assetId;
    private int threatId;        // what the test focuses on, 0 = general review
    private int analystId;       // 0 until scheduled
    private LocalDate date;      // null until scheduled
    private String status;
    private String result;
    private String findings;

    // new request from a model owner
    public Assessment(int id, int assetId, int threatId, String reason) {
        this(id, assetId, threatId, 0, null, REQUESTED, PENDING, reason);
    }

    public Assessment(int id, int assetId, int threatId, int analystId, LocalDate date,
                      String status, String result, String findings) {
        this.id = id;
        this.assetId = assetId;
        this.threatId = threatId;
        this.analystId = analystId;
        this.date = date;
        this.status = status;
        this.result = result;
        this.findings = findings;
    }

    public void schedule(int analystId, LocalDate date) {
        this.analystId = analystId;
        this.date = date;
        this.status = SCHEDULED;
    }

    public void complete(boolean passed, String findings) {
        this.status = COMPLETED;
        this.result = passed ? PASS : FAIL;
        this.findings = findings;
    }

    public String toFileString() {
        return id + "|" + assetId + "|" + threatId + "|" + analystId + "|" + (date == null ? "" : date)
                + "|" + status + "|" + result + "|" + findings;
    }

    public int getId() { return id; }
    public int getAssetId() { return assetId; }
    public int getThreatId() { return threatId; }
    public int getAnalystId() { return analystId; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
    public String getResult() { return result; }
    public String getFindings() { return findings; }
    public void setStatus(String status) { this.status = status; }
}
