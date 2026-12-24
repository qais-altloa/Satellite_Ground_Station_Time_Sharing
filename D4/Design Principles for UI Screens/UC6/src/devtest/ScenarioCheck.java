package devtest;

import controller.ConflictResolutionController;
import domain.Conflict;
import domain.Resolution;

public class ScenarioCheck {
    public static void main(String[] args) {
        ConflictResolutionController c = TestData.newController();
        c.startConflictResolution("C1");
        check(c.checkAlternativeStation(), "C1 finds an alternative station");
        check(c.getRequestToMove().getRequestId().equals("C1-R2"), "C1 moves the later request");
        c.moveContact();
        Conflict r1 = c.finalizeResolution();
        check(r1.getResolution() == Resolution.MOVED_TO_ALTERNATIVE_STATION, "C1 resolved by move");

        c = TestData.newController();
        c.startConflictResolution("C2");
        check(!c.checkAlternativeStation(), "C2 has no available station");
        check(c.proposeSplit().size() == 2, "C2 split proposal has two parts");
        check(c.processSplitDecisions(true, true), "C2 split saved");
        check(c.finalizeResolution().getResolution() == Resolution.SPLIT_ACCEPTED, "C2 resolved by split");

        c = TestData.newController();
        c.startConflictResolution("C2");
        c.checkAlternativeStation();
        c.proposeSplit();
        check(!c.processSplitDecisions(true, false), "C2 split rejected");
        Conflict r2 = c.finalizeResolution();
        check(r2.getResolution() == Resolution.PRIORITY_RULE_APPLIED, "C2 resolved by priority rule");
        check(r2.getWinner().getSatelliteId().equals("CEDAR-2"), "higher priority satellite wins");
        check(r2.getLoser().getMissionPriority() == 4, "loser priority increased 3 -> 4");
        check(c.getLosingRequest().getOperatorId().equals("OP-1"), "losing operator is OP-1");

        c = TestData.newController();
        c.startConflictResolution("C3");
        c.checkAlternativeStation();
        check(c.proposeSplit().isEmpty(), "C3 split not feasible");
        c.applyPriorityRule();
        check(c.finalizeResolution().getResolution() == Resolution.PRIORITY_RULE_APPLIED, "C3 resolved by priority rule");

        try {
            TestData.newController().startConflictResolution("X9");
            check(false, "unknown conflict rejected");
        } catch (IllegalArgumentException e) {
            check(true, "unknown conflict rejected");
        }
        System.out.println("All UC6 scenario checks passed.");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("FAILED: " + what);
        System.out.println("OK  " + what);
    }
}
