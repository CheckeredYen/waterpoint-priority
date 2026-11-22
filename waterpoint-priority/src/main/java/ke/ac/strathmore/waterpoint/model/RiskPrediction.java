package ke.ac.strathmore.waterpoint.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_predictions")
public class RiskPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prediction_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "water_point_id")
    private WaterPoint waterPoint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id")
    private ModelVersion modelVersion;

    private BigDecimal riskScore;
    private String riskBand;
    private LocalDateTime predictedAt = LocalDateTime.now();

    protected RiskPrediction() { }   // Hibernate needs an empty constructor

    public RiskPrediction(WaterPoint waterPoint, ModelVersion modelVersion, double score) {
        this.waterPoint = waterPoint;
        this.modelVersion = modelVersion;
        this.riskScore = BigDecimal.valueOf(score).setScale(4, java.math.RoundingMode.HALF_UP);
        this.riskBand = bandFor(score);
    }

    /** Low below 0.33, High from 0.66, Medium in between. */
    static String bandFor(double score) {
        if (score >= 0.66) return "High";
        if (score >= 0.33) return "Medium";
        return "Low";
    }

    public BigDecimal getRiskScore() {
        return riskScore;
    }

    public WaterPoint getWaterPoint() {
        return waterPoint;
    }

    public Long getId() {
        return id;
    }

    public ModelVersion getModelVersion() {
        return modelVersion;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public LocalDateTime getPredictedAt() {
        return predictedAt;
    }

}