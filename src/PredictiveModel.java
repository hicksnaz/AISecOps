package aisecops;

import java.time.LocalDate;

/**
 * A traditional machine learning model that makes predictions or classifications,
 * like fraud detection or network anomaly detection.
 */
public class PredictiveModel extends AIAsset {
    private String algorithm;            // e.g. "Random forest"
    private String trainingDataSource;
    private boolean externalData;        // trained partly on data from outside the organization?

    public PredictiveModel(int id, String name, int ownerId, String description, String version,
                           String dataSensitivity, String status, LocalDate deployedDate,
                           String algorithm, String trainingDataSource, boolean externalData) {
        super(id, name, ownerId, description, version, dataSensitivity, status, deployedDate);
        this.algorithm = algorithm;
        this.trainingDataSource = trainingDataSource;
        this.externalData = externalData;
    }

    @Override
    public String getType() {
        return "Predictive";
    }

    // outside training data is easier to poison, so it adds more risk
    @Override
    protected int extraRisk() {
        return externalData ? 25 : 5;
    }

    @Override
    public String getExtraDetails() {
        return "Algorithm      : " + algorithm + "\n  Training data  : " + trainingDataSource
                + "\n  External data  : " + (externalData ? "Yes" : "No");
    }

    @Override
    public String toFileString() {
        return "PREDICTIVE|" + baseFileString() + "|" + algorithm + "|" + trainingDataSource + "|" + externalData;
    }

    public String getAlgorithm() { return algorithm; }
    public String getTrainingDataSource() { return trainingDataSource; }
    public boolean usesExternalData() { return externalData; }
}
