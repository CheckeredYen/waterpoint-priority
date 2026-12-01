package ke.ac.strathmore.waterpoint.service;

import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;
import ke.ac.strathmore.waterpoint.repository.RiskPredictionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PriorityService {

    public static final double RISK_WEIGHT = 0.35;
    public static final double POPULATION_WEIGHT = 0.30;
    public static final double DOWNTIME_WEIGHT = 0.20;
    public static final double ACCESS_WEIGHT = 0.15;

    private final RiskPredictionRepository riskPredictionRepository;

    public PriorityService(RiskPredictionRepository riskPredictionRepository) {
        this.riskPredictionRepository = riskPredictionRepository;
    }

    @Transactional(readOnly = true)
    public List<PriorityItem> rankedQueue() {
        List<RiskPrediction> predictions = riskPredictionRepository.findForActiveModel();

        // 1. Find the largest population (needed to scale N between 0 and 1)
        int maxPopulation = 0;
        for (RiskPrediction prediction : predictions) {
            Integer population = prediction.getWaterPoint().getPopulationServed();
            if (population != null && population > maxPopulation) {
                maxPopulation = population;
            }
        }

        // 2. Score every point
        PriorityCalculator calculator = new PriorityCalculator(
                RISK_WEIGHT, POPULATION_WEIGHT, DOWNTIME_WEIGHT, ACCESS_WEIGHT, maxPopulation);
        List<PriorityItem> queue = new ArrayList<>();

        for (RiskPrediction prediction : predictions) {
            WaterPoint point = prediction.getWaterPoint();
            boolean broken = !point.isFunctional();
            double risk = prediction.getRiskScore().doubleValue();

            double r = calculator.riskPart(broken, risk);
            double n = calculator.populationPart(point.getPopulationServed());
            double d = calculator.downtimePart(point.getDowntimeDays());
            double a = calculator.accessPart(point.getNearestWorkingKm());
            double score = calculator.score(broken, risk, point.getPopulationServed(),
                    point.getDowntimeDays(), point.getNearestWorkingKm());

            queue.add(new PriorityItem(point, prediction, score, r, n, d, a));
        }

        // 3. Highest priority first (uses compareTo in PriorityItem)
        Collections.sort(queue);
        return queue;
    }
}