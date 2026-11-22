package ke.ac.strathmore.waterpoint;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WaterpointPriorityApplication {

	public static void main(String[] args) {


		SpringApplication.run(WaterpointPriorityApplication.class, args);

	}
	@org.springframework.context.annotation.Bean
	org.springframework.boot.CommandLineRunner trainOnce(
			ke.ac.strathmore.waterpoint.service.RiskPredictionService service,
			ke.ac.strathmore.waterpoint.repository.ModelVersionRepository models) {
		return args -> {
			if (models.count() == 0) {
				ke.ac.strathmore.waterpoint.model.ModelVersion m = service.trainAndScore();
				System.out.println("Accuracy: " + m.getAccuracy()
						+ "  ROC: " + m.getRocArea() + "  F1: " + m.getF1Score());
			}
		};
	}
}
