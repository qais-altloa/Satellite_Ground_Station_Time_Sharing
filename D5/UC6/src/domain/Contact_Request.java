package domain;

import java.time.LocalDateTime;

public class Contact_Request {
    private String requestId;
    private Integer minPassPerDay;
    private Integer minContactDuration;
    private Integer mandatoryPasses;
    private RequestOutcome outcome = RequestOutcome.PENDING;
    private String rejectionReason;
    private LocalDateTime submittedAt;

    private String operatorId;
    private String satelliteId;
    private Satellite satellite;
    private Contact contact;

    public Contact_Request() { }

    public Contact_Request(String requestId, String operatorId, String satelliteId,
                           Integer minContactDuration, LocalDateTime submittedAt, Contact contact) {
        this.requestId = requestId;
        this.operatorId = operatorId;
        this.satelliteId = satelliteId;
        this.minContactDuration = minContactDuration;
        this.submittedAt = submittedAt;
        this.contact = contact;
    }

    public void accept() {
        this.outcome = RequestOutcome.ACCEPTED;
        this.rejectionReason = null;
    }

    public void reject(String reason) {
        this.outcome = RequestOutcome.REJECTED;
        this.rejectionReason = reason;
    }

    public boolean acceptsDuration(int minutes) {
        return minContactDuration == null || minutes >= minContactDuration;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public Integer getMinPassPerDay() { return minPassPerDay; }
    public void setMinPassPerDay(Integer minPassPerDay) { this.minPassPerDay = minPassPerDay; }

    public Integer getMinContactDuration() { return minContactDuration; }
    public void setMinContactDuration(Integer minContactDuration) { this.minContactDuration = minContactDuration; }

    public Integer getMandatoryPasses() { return mandatoryPasses; }
    public void setMandatoryPasses(Integer mandatoryPasses) { this.mandatoryPasses = mandatoryPasses; }

    public RequestOutcome getOutcome() { return outcome; }
    public void setOutcome(RequestOutcome outcome) { this.outcome = outcome; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public String getOperatorId() { return operatorId; }
    public void setOperatorId(String operatorId) { this.operatorId = operatorId; }

    public String getSatelliteId() { return satelliteId; }
    public void setSatelliteId(String satelliteId) { this.satelliteId = satelliteId; }

    public Satellite getSatellite() { return satellite; }
    public void setSatellite(Satellite satellite) { this.satellite = satellite; }

    public Contact getContact() { return contact; }
    public void setContact(Contact contact) { this.contact = contact; }

    @Override
    public String toString() {
        return requestId + " (operator " + operatorId + ", satellite " + satelliteId
                + ", submitted " + submittedAt + ", " + outcome + ")";
    }
}
