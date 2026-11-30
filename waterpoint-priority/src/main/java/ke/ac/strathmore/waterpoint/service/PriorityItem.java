package ke.ac.strathmore.waterpoint.service;

import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;

public class PriorityItem implements Comparable<PriorityItem> {

    private final WaterPoint waterPoint;
    private final RiskPrediction prediction;
    private final double score;

    public PriorityItem(WaterPoint waterPoint, RiskPrediction prediction, double score) {
        this.waterPoint = waterPoint;
        this.prediction = prediction;
        this.score = score;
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
}