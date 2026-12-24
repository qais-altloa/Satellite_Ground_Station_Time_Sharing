package devtest;

import controller.ConflictResolutionController;
import dao.ConflictDAO;
import dao.ContactDAO;
import dao.ContactRequestDAO;
import dao.GroundStationDAO;
import dao.PassDAO;
import dao.SatelliteDAO;
import domain.*;

import java.time.LocalDateTime;
import java.util.*;

public class TestData {
    public static ConflictResolutionController newController() {
        return new ConflictResolutionController(new FakeConflictDAO(), new FakeRequestDAO(),
                new FakePassDAO(), new FakeStationDAO(), new FakeContactDAO(), new FakeSatelliteDAO());
    }

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 27, 10, 0);
    private static final Map<String, Satellite> SATELLITES = new HashMap<>();
    static {
        SATELLITES.put("ATLAS-1", new Satellite("ATLAS-1", "Atlas 1", 3));
        SATELLITES.put("CEDAR-2", new Satellite("CEDAR-2", "Cedar-2", 5));
    }

    static class FakeConflictDAO extends ConflictDAO {
        @Override public List<Conflict> findOpenConflicts() {
            List<Conflict> list = new ArrayList<>();
            list.add(new Conflict("C1", BASE.minusDays(1)));
            list.add(new Conflict("C2", BASE.minusDays(1).plusHours(2)));
            list.add(new Conflict("C3", BASE.minusDays(1).plusHours(4)));
            return list;
        }
        @Override public Conflict findConflict(String id) {
            if (!Arrays.asList("C1", "C2", "C3").contains(id)) return null;
            return new Conflict(id, BASE.minusDays(1));
        }
        @Override public boolean persistFinalConflictResolution(Conflict c) {
            System.out.println("[fake DB] saved conflict " + c.getConflictId() + " -> " + c.getResolution());
            return true;
        }
    }

    static class FakeRequestDAO extends ContactRequestDAO {
        @Override public List<Contact_Request> findCompetingRequests(String conflictId) {
            int minDuration = conflictId.equals("C3") ? 30 : 15;
            Contact c1 = new Contact("CT-" + conflictId + "-1", conflictId + "-R1", "P-" + conflictId, "GS-05", BASE, BASE.plusMinutes(40));
            Contact c2 = new Contact("CT-" + conflictId + "-2", conflictId + "-R2", "P-" + conflictId, "GS-05", BASE, BASE.plusMinutes(40));
            List<Contact_Request> list = new ArrayList<>();
            list.add(new Contact_Request(conflictId + "-R1", "OP-1", "ATLAS-1", minDuration, BASE.minusDays(5), c1));
            list.add(new Contact_Request(conflictId + "-R2", "OP-2", "CEDAR-2", minDuration, BASE.minusDays(3), c2));
            return list;
        }
    }

    static class FakePassDAO extends PassDAO {
        @Override public List<Pass> findCandidatePasses(String requestId) {
            String conflictId = requestId.substring(0, 2);
            return Collections.singletonList(new Pass("ALT-" + conflictId, "GS-07", BASE, BASE.plusMinutes(40)));
        }
    }

    static class FakeStationDAO extends GroundStationDAO {
        @Override public List<GroundStation> findCompatibleAvailableStations(List<String> passIds) {
            if (passIds.contains("ALT-C1")) {
                return Collections.singletonList(new GroundStation("GS-07", "North Ridge GS-07", StationStatus.AVAILABLE, true));
            }

            return Collections.singletonList(new GroundStation("GS-03", "West Valley GS-03", StationStatus.MAINTENANCE, true));
        }
    }

    static class FakeContactDAO extends ContactDAO {
        @Override public boolean updateContactStation(String contactId, String stationId) {
            System.out.println("[fake DB] contact " + contactId + " moved to " + stationId);
            return true;
        }
        @Override public boolean saveSplitContacts(String originalId, List<Contact> parts) {
            System.out.println("[fake DB] " + originalId + " replaced by " + parts);
            return true;
        }
    }

    static class FakeSatelliteDAO extends SatelliteDAO {
        @Override public Satellite findSatellite(String id) {
            Satellite s = SATELLITES.get(id);
            return s == null ? null : new Satellite(s.getSatelliteId(), s.getName(), s.getMissionPriority());
        }
        @Override public boolean updateMissionPriority(String id, int priority) {
            System.out.println("[fake DB] satellite " + id + " priority -> " + priority);
            return true;
        }
    }
}
