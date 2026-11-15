package ke.ac.strathmore.waterpoint.repository;

import ke.ac.strathmore.waterpoint.model.WaterPoint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaterPointRepository extends JpaRepository<WaterPoint, Long> {
    long countByStatus(String status);
}
