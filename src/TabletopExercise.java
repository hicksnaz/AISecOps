package aisecops;

import java.time.LocalDate;

/**
 * A practice exercise where the team talks through how they would respond to an AI incident.
 */
public class TabletopExercise extends SecurityTraining {
    private String scenario;
    private int threatId;    // the threat the scenario is about

    public TabletopExercise(int id, String title, LocalDate date, String time, String location,
                            int capacity, String status, String description, String scenario, int threatId) {
        super(id, title, date, time, location, capacity, status, description);
        this.scenario = scenario;
        this.threatId = threatId;
    }

    @Override
    public String getTrainingType() {
        return "Exercise";
    }

    @Override
    public String getExtraDetails() {
        return "Scenario   : " + scenario + "\n  Threat     : #" + threatId;
    }

    @Override
    public String toFileString() {
        return "EXERCISE|" + baseFileString() + "|" + scenario + "|" + threatId;
    }

    public String getScenario() { return scenario; }
    public int getThreatId() { return threatId; }
}
