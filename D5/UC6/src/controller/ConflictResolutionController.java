package controller;

import dao.ConflictDAO;
import dao.ContactDAO;
import dao.ContactRequestDAO;
import dao.GroundStationDAO;
import dao.PassDAO;
import dao.SatelliteDAO;
import domain.Conflict;
import domain.Contact;
import domain.Contact_Request;
import domain.GroundStation;
import domain.Pass;
import domain.Satellite;

import java.util.ArrayList;
import java.util.List;

public class ConflictResolutionController {
    private final ConflictDAO conflictDAO;
    private final ContactRequestDAO requestDAO;
    private final PassDAO passDAO;
    private final GroundStationDAO stationDAO;
    private final ContactDAO contactDAO;
    private final SatelliteDAO satelliteDAO;

    private Conflict currentConflict;
    private Contact_Request requestToMove;
    private GroundStation selectedStation;
    private List<Contact> proposedSplit = new ArrayList<>();

    public ConflictResolutionController() {
        this(new ConflictDAO(), new ContactRequestDAO(), new PassDAO(),
             new GroundStationDAO(), new ContactDAO(), new SatelliteDAO());
    }

    public ConflictResolutionController(ConflictDAO conflictDAO, ContactRequestDAO requestDAO,
                                        PassDAO passDAO, GroundStationDAO stationDAO,
                                        ContactDAO contactDAO, SatelliteDAO satelliteDAO) {
        this.conflictDAO = conflictDAO;
        this.requestDAO = requestDAO;
        this.passDAO = passDAO;
        this.stationDAO = stationDAO;
        this.contactDAO = contactDAO;
        this.satelliteDAO = satelliteDAO;
    }

    public List<Conflict> listOpenConflicts() {
        return conflictDAO.findOpenConflicts();
    }

    public Conflict startConflictResolution(String conflictId) {
        Conflict conflict = conflictDAO.findConflict(conflictId);
        if (conflict == null) {
            throw new IllegalArgumentException("Conflict " + conflictId + " was not found.");
        }
        if (conflict.isResolved()) {
            throw new IllegalStateException("Conflict " + conflictId + " is already resolved.");
        }

        List<Contact_Request> requests = requestDAO.findCompetingRequests(conflictId);
        for (Contact_Request r : requests) {
            conflict.addRequest(r);
        }
        if (!conflict.isValid()) {
            throw new IllegalStateException("Conflict " + conflictId + " has fewer than two competing requests.");
        }

        currentConflict = conflict;
        requestToMove = null;
        selectedStation = null;
        proposedSplit = new ArrayList<>();
        return conflict;
    }

    public boolean checkAlternativeStation() {
        requireConflict();
        requestToMove = currentConflict.selectRequestToMove();

        List<String> passIds = new ArrayList<>();
        for (Pass p : passDAO.findCandidatePasses(requestToMove.getRequestId())) {
            passIds.add(p.getPassId());
        }
        if (passIds.isEmpty()) {
            selectedStation = null;
            return false;
        }

        String currentStationId = requestToMove.getContact().getStationId();
        selectedStation = null;
        for (GroundStation gs : stationDAO.findCompatibleAvailableStations(passIds)) {
            if (gs.isAvailable() && !gs.getStationId().equals(currentStationId)) {
                selectedStation = gs;
                break;
            }
        }
        return selectedStation != null;
    }

    public boolean moveContact() {
        requireConflict();
        if (selectedStation == null) {
            throw new IllegalStateException("No alternative station was selected.");
        }
        Contact contact = requestToMove.getContact();
        boolean saved = contactDAO.updateContactStation(contact.getContactId(), selectedStation.getStationId());
        if (saved) {
            currentConflict.resolveByMove(requestToMove, selectedStation);
        }
        return saved;
    }

    public List<Contact> proposeSplit() {
        requireConflict();
        proposedSplit = currentConflict.proposeSplit();
        return proposedSplit;
    }

    public boolean processSplitDecisions(boolean firstOperatorAccepts, boolean secondOperatorAccepts) {
        requireConflict();
        if (firstOperatorAccepts && secondOperatorAccepts && !proposedSplit.isEmpty()) {
            String originalContactId = currentConflict.getInvolvedRequests().get(0).getContact().getContactId();
            boolean saved = contactDAO.saveSplitContacts(originalContactId, proposedSplit);
            if (saved) {
                currentConflict.resolveBySplit(proposedSplit);
            }
            return saved;
        }
        applyPriorityRule();
        return false;
    }

    public Satellite applyPriorityRule() {
        requireConflict();
        for (Contact_Request r : currentConflict.getInvolvedRequests()) {
            Satellite sat = satelliteDAO.findSatellite(r.getSatelliteId());
            if (sat == null) {
                throw new IllegalStateException("Satellite " + r.getSatelliteId() + " was not found.");
            }
            r.setSatellite(sat);
        }

        Satellite winner = currentConflict.applyPriorityRule();

        Satellite loser = currentConflict.getLoser();
        if (loser != null) {
            satelliteDAO.updateMissionPriority(loser.getSatelliteId(), loser.getMissionPriority());
        }
        return winner;
    }

    public Conflict finalizeResolution() {
        requireConflict();
        if (!currentConflict.isResolved()) {
            throw new IllegalStateException("The conflict has not been resolved yet.");
        }
        conflictDAO.persistFinalConflictResolution(currentConflict);
        return currentConflict;
    }

    public Contact_Request getLosingRequest() {
        return currentConflict == null ? null : currentConflict.getLosingRequest();
    }

    public GroundStation getSelectedStation() { return selectedStation; }
    public Contact_Request getRequestToMove() { return requestToMove; }
    public Conflict getCurrentConflict() { return currentConflict; }

    private void requireConflict() {
        if (currentConflict == null) {
            throw new IllegalStateException("Start the conflict resolution first.");
        }
    }
}
