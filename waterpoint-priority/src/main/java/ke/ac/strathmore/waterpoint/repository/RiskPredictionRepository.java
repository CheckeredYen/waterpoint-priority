package ke.ac.strathmore.waterpoint.repository;

import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RiskPredictionRepository extends JpaRepository<RiskPrediction, Long> {
    @Query("SELECT p FROM RiskPrediction p JOIN FETCH p.waterPoint WHERE p.modelVersion.isActive = true")
    List<RiskPrediction> findForActiveModel();
}
