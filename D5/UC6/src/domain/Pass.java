package domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Pass {
    private String passId;
    private LocalDate passDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime aosTime;
    private LocalDateTime losTime;
    private Double maxElevationDeg;
    private Boolean weatherRiskFlag;
    private String stationId;

    public Pass() { }

    public Pass(String passId, String stationId, LocalDateTime startTime, LocalDateTime endTime) {
        this.passId = passId;
        this.stationId = stationId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.passDate = startTime.toLocalDate();
    }

    public Integer getDurationMinutes() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return (int) Duration.between(startTime, endTime).toMinutes();
    }

    public String getPassId() { return passId; }
    public void setPassId(String passId) { this.passId = passId; }

    public LocalDate getPassDate() { return passDate; }
    public void setPassDate(LocalDate passDate) { this.passDate = passDate; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public LocalDateTime getAosTime() { return aosTime; }
    public void setAosTime(LocalDateTime aosTime) { this.aosTime = aosTime; }

    public LocalDateTime getLosTime() { return losTime; }
    public void setLosTime(LocalDateTime losTime) { this.losTime = losTime; }

    public Double getMaxElevationDeg() { return maxElevationDeg; }
    public void setMaxElevationDeg(Double maxElevationDeg) { this.maxElevationDeg = maxElevationDeg; }

    public Boolean getWeatherRiskFlag() { return weatherRiskFlag; }
    public void setWeatherRiskFlag(Boolean weatherRiskFlag) { this.weatherRiskFlag = weatherRiskFlag; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }
}
