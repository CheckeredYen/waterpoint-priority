package ke.ac.strathmore.waterpoint.service;

public class PriorityCalculator {
    public static final int DOWNTIME_CAP_DAYS = 90;
    public static final double ACCESS_CAP_KM = 2.0;

    private final double riskWeight;
    private final double populationWeight;
    private final double downtimeWeight;
    private final double accessWeight;
    private final int maxPopulation;

    public PriorityCalculator( double riskWeight, double populationWeight,
                               double downtimeWeight, double accessWeight,
                               int maxPopulation) {
        double total =riskWeight + populationWeight + downtimeWeight + accessWeight;
        if (Math.abs(total - 1.0 ) > 0.01) {
            throw new IllegalArgumentException("Weights must add up tp 1.0 but add up to" + total);
        }
        this.riskWeight = riskWeight;
        this.populationWeight = populationWeight;
        this.downtimeWeight = downtimeWeight;
        this.accessWeight = accessWeight;
        this.maxPopulation = maxPopulation;
    }
    public double riskPart(boolean isBroken, double riskScore) {
        if (isBroken) {
            return 1.0;
        }
        return riskScore;
    }

    public double populationPart(Integer population) {
        if (population == null || population <= 0) {
            return 0.0;
        }
        return Math.log(1 + population) / Math.log(1 + maxPopulation);
    }

    public double downtimePart(long daysOut) {
        if (daysOut <= 0) {
            return 0.0;
        }
        double part = (double) daysOut / DOWNTIME_CAP_DAYS;
        return Math.min(part, 1.0);
    }

    public double accessPart(Double distanceKm) {
        if (distanceKm == null) {
            return 1.0;
        }
        double part = distanceKm / ACCESS_CAP_KM;
        return Math.min(part, 1.0);
    }

    public double score(boolean isBroken, double riskScore, Integer population,
                        long daysOut, Double distanceKm) {
        double r = riskPart(isBroken, riskScore);
        double n = populationPart(population);
        double d = downtimePart(daysOut);
        double a = accessPart(distanceKm);
        return riskWeight * r + populationWeight * n + downtimeWeight * d + accessWeight * a;

    }
}

