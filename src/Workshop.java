package aisecops;

import java.time.LocalDate;

public class Workshop extends SecurityTraining {
    private String presenter;
    private String topic;

    public Workshop(int id, String title, LocalDate date, String time, String location,
                    int capacity, String status, String description, String presenter, String topic) {
        super(id, title, date, time, location, capacity, status, description);
        this.presenter = presenter;
        this.topic = topic;
    }

    @Override
    public String getTrainingType() {
        return "Workshop";
    }

    @Override
    public String getExtraDetails() {
        return "Presenter  : " + presenter + "\n  Topic      : " + topic;
    }

    @Override
    public String toFileString() {
        return "WORKSHOP|" + baseFileString() + "|" + presenter + "|" + topic;
    }

    public String getPresenter() { return presenter; }
    public String getTopic() { return topic; }
}
