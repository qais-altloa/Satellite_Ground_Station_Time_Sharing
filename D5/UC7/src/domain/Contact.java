package domain;
import java.time.*;
public class Contact {
    private final String contactId,requestId,satelliteId,stationId,passId; private final LocalDateTime startTime,endTime; private final int durationMinutes; private final boolean replacement;
    public Contact(String id,String requestId,String sat,String station,String pass,LocalDateTime start,LocalDateTime end,int duration,boolean replacement){this.contactId=id;this.requestId=requestId;this.satelliteId=sat;this.stationId=station;this.passId=pass;this.startTime=start;this.endTime=end;this.durationMinutes=duration;this.replacement=replacement;}
    public String getContactId(){return contactId;} public String getRequestId(){return requestId;} public String getSatelliteId(){return satelliteId;} public String getStationId(){return stationId;} public String getPassId(){return passId;}
    public int getDurationMinutes(){return durationMinutes;} public boolean isReplacement(){return replacement;} public LocalDateTime getStartTime(){return startTime;} public LocalDateTime getEndTime(){return endTime;}
}
