package ke.ac.strathmore.waterpoint.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "water_points")
public class WaterPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "water_point_id")
    private Long id;
    private String sourceRef;
    private String county;
    private String subCounty;
    private String ward;
    private Double latitude;
    private Double longitude;
    private String sourceType;
    private String techGroup;
    private String managementType;
    private Integer installYear;
    private Integer populationServed;
    private BigDecimal distanceToTown;
    private BigDecimal distanceToPrimary;
    private Boolean isUrban;
    private String status;
    private LocalDate statusDate;
    private LocalDate outOfServiceSince;
    private Double nearestWorkingKm;
    // --- Behaviour (the operations from your class diagram) ---

    public boolean isFunctional() {
        return "functional".equals(status);
    }

    /** Age when the status was reported; null if the install year is unknown. */
    public Integer getAgeAtReport() {
        if (installYear == null || statusDate == null) return null;
        return statusDate.getYear() - installYear;
    }

    /** Days out of service; 0 for working points. */
    public long getDowntimeDays() {
        if (isFunctional() || outOfServiceSince == null) return 0;
        return ChronoUnit.DAYS.between(outOfServiceSince, LocalDate.now());
    }

    // Getters and setters: generate them, don't type them

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    public void setSourceRef(String sourceRef) {
        this.sourceRef = sourceRef;
    }

    public String getCounty() {
        return county;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public String getSubCounty() {
        return subCounty;
    }

    public void setSubCounty(String subCounty) {
        this.subCounty = subCounty;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getTechGroup() {
        return techGroup;
    }

    public void setTechGroup(String techGroup) {
        this.techGroup = techGroup;
    }

    public String getManagementType() {
        return managementType;
    }

    public void setManagementType(String managementType) {
        this.managementType = managementType;
    }

    public Integer getInstallYear() {
        return installYear;
    }

    public void setInstallYear(Integer installYear) {
        this.installYear = installYear;
    }

    public Integer getPopulationServed() {
        return populationServed;
    }

    public void setPopulationServed(Integer populationServed) {
        this.populationServed = populationServed;
    }

    public BigDecimal getDistanceToTown() {
        return distanceToTown;
    }

    public void setDistanceToTown(BigDecimal distanceToTown) {
        this.distanceToTown = distanceToTown;
    }

    public BigDecimal getDistanceToPrimary() {
        return distanceToPrimary;
    }

    public void setDistanceToPrimary(BigDecimal distanceToPrimary) {
        this.distanceToPrimary = distanceToPrimary;
    }

    public Boolean getUrban() {
        return isUrban;
    }

    public void setUrban(Boolean urban) {
        isUrban = urban;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getStatusDate() {
        return statusDate;
    }

    public void setStatusDate(LocalDate statusDate) {
        this.statusDate = statusDate;
    }

    public LocalDate getOutOfServiceSince() {
        return outOfServiceSince;
    }

    public void setOutOfServiceSince(LocalDate outOfServiceSince) {
        this.outOfServiceSince = outOfServiceSince;
    }

    public Double getNearestWorkingKm() {
        return nearestWorkingKm;
    }
}