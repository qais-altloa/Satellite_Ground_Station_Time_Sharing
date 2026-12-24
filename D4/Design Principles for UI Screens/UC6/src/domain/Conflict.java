package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Conflict {
    private String conflictId;
    private LocalDateTime detectedAt;
    private Resolution resolution = Resolution.UNRESOLVED;
    private Satellite winningSatellite;
    private Satellite losingSatellite;
    private String decisionReason;
    private final List<Contact_Request> involvedRequests = new ArrayList<>();
    private final List<Contact> resultingContacts = new ArrayList<>();

    public Conflict() { }

    public Conflict(String conflictId, LocalDateTime detectedAt) {
        this.conflictId = conflictId;
        this.detectedAt = detectedAt;
    }

    public void addRequest(Contact_Request request) {
        involvedRequests.add(request);
    }

    public boolean isValid() {
        return involvedRequests.size() >= 2;
    }

    public boolean isResolved() {
        return resolution != Resolution.UNRESOLVED;
    }

    public Contact_Request selectRequestToMove() {
        Contact_Request latest = involvedRequests.get(0);
        for (Contact_Request r : involvedRequests) {
            if (r.getSubmittedAt().isAfter(latest.getSubmittedAt())) {
                latest = r;
            }
        }
        return latest;
    }

    public void resolveByMove(Contact_Request movedRequest, GroundStation station) {
        movedRequest.getContact().moveTo(station);
        for (Contact_Request r : involvedRequests) {
            r.accept();
        }
        resultingContacts.clear();
        resultingContacts.add(movedRequest.getContact());
        resolution = Resolution.MOVED_TO_ALTERNATIVE_STATION;
    }

    public List<Contact> proposeSplit() {
        Contact_Request first = involvedRequests.get(0);
        Contact_Request second = involvedRequests.get(1);
        if (second.getSubmittedAt().isBefore(first.getSubmittedAt())) {
            Contact_Request tmp = first;
            first = second;
            second = tmp;
        }

        Contact contested = first.getContact();
        List<Contact> halves = contested.splitInHalf(first.getRequestId(), second.getRequestId());

        int halfMinutes = halves.get(0).getDurationMinutes();
        if (!first.acceptsDuration(halfMinutes) || !second.acceptsDuration(halfMinutes)) {
            return Collections.emptyList();
        }
        return halves;
    }

    public void resolveBySplit(List<Contact> splitContacts) {
        for (Contact_Request r : involvedRequests) {
            r.accept();
        }
        resultingContacts.clear();
        resultingContacts.addAll(splitContacts);
        resolution = Resolution.SPLIT_ACCEPTED;
    }

    public Satellite applyPriorityRule() {
        Contact_Request winner = involvedRequests.get(0);
        for (Contact_Request r : involvedRequests) {
            Satellite candidate = r.getSatellite();
            Satellite best = winner.getSatellite();
            boolean higher = candidate.hasHigherPriorityThan(best);
            boolean tieButEarlier = candidate.getMissionPriority() == best.getMissionPriority()
                    && r.getSubmittedAt().isBefore(winner.getSubmittedAt());
            if (higher || tieButEarlier) {
                winner = r;
            }
        }

        winningSatellite = winner.getSatellite();
        boolean tie = false;
        for (Contact_Request r : involvedRequests) {
            if (r != winner && r.getSatellite().getMissionPriority() == winningSatellite.getMissionPriority()) {
                tie = true;
            }
        }
        decisionReason = tie
                ? "Equal mission priority, the earlier request keeps the slot"
                : "Higher mission priority";
        resultingContacts.clear();
        resultingContacts.add(winner.getContact());

        for (Contact_Request r : involvedRequests) {
            if (r == winner) {
                r.accept();
            } else {
                r.reject("Slot given to " + winningSatellite.getName() + ": " + decisionReason
                        + ". Your satellite's priority was increased for the next conflict.");
                losingSatellite = r.getSatellite();
                losingSatellite.increasePriority();
            }
        }

        resolution = Resolution.PRIORITY_RULE_APPLIED;
        return winningSatellite;
    }

    public Contact_Request getLosingRequest() {
        for (Contact_Request r : involvedRequests) {
            if (r.getOutcome() == RequestOutcome.REJECTED) {
                return r;
            }
        }
        return null;
    }

    public Satellite getWinner() { return winningSatellite; }
    public String getDecisionReason() { return decisionReason; }
    public Satellite getLoser() { return losingSatellite; }

    public String getConflictId() { return conflictId; }
    public void setConflictId(String conflictId) { this.conflictId = conflictId; }

    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }

    public Resolution getResolution() { return resolution; }
    public void setResolution(Resolution resolution) { this.resolution = resolution; }

    public void setWinningSatellite(Satellite winningSatellite) { this.winningSatellite = winningSatellite; }

    public List<Contact_Request> getInvolvedRequests() { return involvedRequests; }
    public List<Contact> getResultingContacts() { return resultingContacts; }
}
