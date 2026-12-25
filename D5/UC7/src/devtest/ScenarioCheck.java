package devtest;
import controller.AllocateGroundStationTimeController; import controller.AllocateGroundStationTimeController.CreditSummary; import domain.*;
public class ScenarioCheck {
 public static void main(String[] args){
  AllocateGroundStationTimeController c=TestData.newController(); c.requestAllocationOverview("2026-12");
  CreditSummary cs=c.selectMission("UNI-01","SAT-01"); check(cs.getRemainingCredits()==600,"new university starts with 600 credits");check(cs.getFreePassesRemaining()==50,"new science mission receives 50 free passes in launch window");
  Contact free=c.allocateStationTime("SAT-01","GS-01","PASS-01",30);check(free.getDurationMinutes()==30,"allocates contact within pass duration");
  Contact replacement=c.allocateReplacementPass("SAT-01","PASS-OLD");check(replacement.isReplacement(),"records replacement for station failure");
  AllocationSummary summary=c.confirmAllocation();check(summary.getContacts().size()==2,"confirmation includes contact and replacement");check(summary.getRemainingCredits()==600,"free pass does not consume university credits");check(summary.getReplacementPassesOwed()==1,"replacement obligation is cleared for compensated pass");
  c=TestData.newController();c.selectMission("UNI-01","SAT-01");try{c.allocateReplacementPass("SAT-01","PASS-EXPIRED");throw new AssertionError("expired replacement accepted");}catch(IllegalStateException expected){check(true,"rejects replacement after seven-day window");}
  c=TestData.newController();c.selectMission("UNI-01","SAT-01");try{c.allocateStationTime("SAT-01","GS-02","PASS-01",30);throw new AssertionError("station mismatch accepted");}catch(IllegalStateException expected){check(true,"rejects station that is not assigned to pass");}
  c=TestData.newController();c.selectMission("UNI-02","SAT-02");try{c.allocateStationTime("SAT-02","GS-01","PASS-01",30);throw new AssertionError("cross-mission pass accepted");}catch(IllegalStateException expected){check(true,"rejects pass belonging to another mission");}
  c=TestData.newController();c.selectMission("UNI-02","SAT-02");c.allocateStationTime("SAT-02","GS-01","PASS-03",30);AllocationSummary paid=c.confirmAllocation();check(paid.getUsedCredits()==30&&paid.getRemainingCredits()==570,"charges one credit per allocated contact minute");
  c=TestData.newController();c.selectMission("UNI-01","SAT-01");try{c.allocateStationTime("SAT-01","GS-03","PASS-UNLICENSED",30);throw new AssertionError("unlicensed frequency accepted");}catch(IllegalStateException expected){check(expected.getMessage().contains("license"),"rejects frequency without a valid pass-date license");}
  System.out.println("All UC7 scenario checks passed");
 }
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);System.out.println("OK  "+message);}
}
