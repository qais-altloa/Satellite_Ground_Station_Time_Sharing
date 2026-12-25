package domain;
import java.time.*;
public class Pass {
    private final String passId, satelliteId, stationId, frequencyBand; private final LocalDateTime startTime,endTime; private final boolean weatherRisk;
    private boolean allocated, missedDueToStationFailure; private boolean replacementAllocated;
    public Pass(String id,String sat,String station,String band,LocalDateTime start,LocalDateTime end,boolean weatherRisk){this.passId=id;this.satelliteId=sat;this.stationId=station;this.frequencyBand=band;this.startTime=start;this.endTime=end;this.weatherRisk=weatherRisk;}
    public String getPassId(){return passId;} public String getSatelliteId(){return satelliteId;} public String getStationId(){return stationId;} public String getFrequencyBand(){return frequencyBand;}
    public java.time.LocalDate getPassDate(){return startTime.toLocalDate();} public LocalDateTime getStartTime(){return startTime;} public LocalDateTime getEndTime(){return endTime;} public int getDurationMinutes(){return (int)Duration.between(startTime,endTime).toMinutes();}
    public boolean isWeatherRisk(){return weatherRisk;} public boolean isAllocated(){return allocated;} public void markAllocated(){allocated=true;}
    public boolean isMissedDueToStationFailure(){return missedDueToStationFailure;} public void setMissedDueToStationFailure(boolean v){missedDueToStationFailure=v;}
    public boolean isReplacementAllocated(){return replacementAllocated;} public void markReplacementAllocated(){replacementAllocated=true;}
}
