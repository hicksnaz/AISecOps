package aisecops;

import java.time.LocalDate;

/**
 * Links a person to a training. Kept after it is cancelled so participation history is never lost.
 */
public class TrainingRegistration {
    public static final String REGISTERED = "Registered";
    public static final String CANCELLED = "Cancelled";
    public static final String ATTENDED = "Attended";
    public static final String NO_SHOW = "No-show";

    private int id;
    private int trainingId;
    private int userId;
    private LocalDate dateRegistered;
    private String status;

    public TrainingRegistration(int id, int trainingId, int userId) {
        this(id, trainingId, userId, LocalDate.now(), REGISTERED);
    }

    public TrainingRegistration(int id, int trainingId, int userId, LocalDate dateRegistered, String status) {
        this.id = id;
        this.trainingId = trainingId;
        this.userId = userId;
        this.dateRegistered = dateRegistered;
        this.status = status;
    }

    // a cancelled registration does not take up a seat
    public boolean isActive() {
        return !status.equals(CANCELLED);
    }

    public String toFileString() {
        return id + "|" + trainingId + "|" + userId + "|" + dateRegistered + "|" + status;
    }

    public int getId() { return id; }
    public int getTrainingId() { return trainingId; }
    public int getUserId() { return userId; }
    public LocalDate getDateRegistered() { return dateRegistered; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
