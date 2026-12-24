package domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Contact {
    private String contactId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ContactStatus status = ContactStatus.SCHEDULED;
    private String passId;
    private String stationId;
    private String requestId;

    public Contact() { }

    public Contact(String contactId, String requestId, String passId, String stationId,
                   LocalDateTime startTime, LocalDateTime endTime) {
        this.contactId = contactId;
        this.requestId = requestId;
        this.passId = passId;
        this.stationId = stationId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Boolean isActive() {
        return status == ContactStatus.SCHEDULED
                || status == ContactStatus.MOVED
                || status == ContactStatus.SPLIT;
    }

    public int getDurationMinutes() {
        return (int) Duration.between(startTime, endTime).toMinutes();
    }

    public void moveTo(GroundStation station) {
        this.stationId = station.getStationId();
        this.status = ContactStatus.MOVED;
    }

    public List<Contact> splitInHalf(String firstRequestId, String secondRequestId) {
        LocalDateTime middle = startTime.plusMinutes(getDurationMinutes() / 2);

        Contact first = new Contact(contactId + "-S1", firstRequestId, passId, stationId, startTime, middle);
        Contact second = new Contact(contactId + "-S2", secondRequestId, passId, stationId, middle, endTime);
        first.setStatus(ContactStatus.SPLIT);
        second.setStatus(ContactStatus.SPLIT);

        List<Contact> parts = new ArrayList<>();
        parts.add(first);
        parts.add(second);
        return parts;
    }

    public String getContactId() { return contactId; }
    public void setContactId(String contactId) { this.contactId = contactId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public ContactStatus getStatus() { return status; }
    public void setStatus(ContactStatus status) { this.status = status; }

    public String getPassId() { return passId; }
    public void setPassId(String passId) { this.passId = passId; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    @Override
    public String toString() {
        return contactId + " [" + startTime.toLocalTime() + " - " + endTime.toLocalTime()
                + ", station " + stationId + ", " + status + "]";
    }
}
