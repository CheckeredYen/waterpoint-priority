package ke.ac.strathmore.waterpoint.service;

import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;

public class PriorityItem implements Comparable<PriorityItem> {

    private final WaterPoint waterPoint;
    private final RiskPrediction prediction;
    private final double score;
    private final double riskPart;
    private final double populationPart;
    private final double downtimePart;
    private final double accessPart;

    public PriorityItem(WaterPoint waterPoint, RiskPrediction prediction, double score,
                        double riskPart, double populationPart, double downtimePart, double accessPart) {
        this.waterPoint = waterPoint;
        this.prediction = prediction;
        this.score = score;
        this.riskPart = riskPart;
        this.populationPart = populationPart;
        this.downtimePart = downtimePart;
        this.accessPart = accessPart;
    }

    @Override
    public int compareTo(PriorityItem other) {
        return Double.compare(other.score, this.score);
    }

    // generate getters for the three fields

    public WaterPoint getWaterPoint() {
        return waterPoint;
    }

    public RiskPrediction getPrediction() {
        return prediction;
    }

    public double getScore() {
        return score;
    }

    public double getRiskPart() {
        return riskPart;
    }

    public double getAccessPart() {
        return accessPart;
    }

    public double getPopulationPart() {
        return populationPart;
    }

    public double getDowntimePart() {
        return downtimePart;
    }
}