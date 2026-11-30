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
        PriorityCalculator calculator = new PriorityCalculator(0.35, 0.30, 0.20, 0.15, maxPopulation);
        List<PriorityItem> queue = new ArrayList<>();

        for (RiskPrediction prediction : predictions) {
            WaterPoint point = prediction.getWaterPoint();
            double score = calculator.score(
                    !point.isFunctional(),
                    prediction.getRiskScore().doubleValue(),
                    point.getPopulationServed(),
                    point.getDowntimeDays(),
                    point.getNearestWorkingKm());
            queue.add(new PriorityItem(point, prediction, score));
        }

        // 3. Highest priority first (uses compareTo in PriorityItem)
        Collections.sort(queue);
        return queue;
    }
}