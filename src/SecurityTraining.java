package aisecops;

import java.time.LocalDate;

/**
 * A training event staff can register for. Workshop and TabletopExercise extend this class.
 */
public abstract class SecurityTraining {
    public static final String SCHEDULED = "Scheduled";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    private int id;
    private String title;
    private LocalDate date;
    private String time;
    private String location;
    private int capacity;
    private String status;
    private String description;

    public SecurityTraining(int id, String title, LocalDate date, String time, String location,
                            int capacity, String status, String description) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.location = location;
        this.capacity = capacity;
        this.status = status;
        this.description = description;
    }

    public abstract String getTrainingType();

    public abstract String getExtraDetails();

    public abstract String toFileString();

    protected String baseFileString() {
        return id + "|" + title + "|" + date + "|" + time + "|" + location + "|" + capacity + "|" + status + "|" + description;
    }

    // people can only register for scheduled trainings that haven't happened yet
    public boolean isOpenForRegistration() {
        return status.equals(SCHEDULED) && date.isAfter(LocalDate.now());
    }

    public void displayDetails() {
        System.out.println(getTrainingType() + " #" + id + ": " + title);
        System.out.println("  When       : " + date + " at " + time);
        System.out.println("  Where      : " + location);
        System.out.println("  Capacity   : " + capacity);
        System.out.println("  Status     : " + status);
        System.out.println("  About      : " + description);
        System.out.println("  " + getExtraDetails());
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public LocalDate getDate() { return date; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
    public void setStatus(String status) { this.status = status; }

    public void setCapacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
    }
}
