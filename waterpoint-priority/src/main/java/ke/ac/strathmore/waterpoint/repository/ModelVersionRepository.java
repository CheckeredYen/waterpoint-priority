package ke.ac.strathmore.waterpoint.repository;

import ke.ac.strathmore.waterpoint.model.ModelVersion;
import ke.ac.strathmore.waterpoint.model.WaterPoint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, Long> { }
