package ke.ac.strathmore.waterpoint.repository;

import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskPredictionRepository extends JpaRepository<RiskPrediction, Long> { }
