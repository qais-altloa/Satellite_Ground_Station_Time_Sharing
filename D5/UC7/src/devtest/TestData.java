package devtest;
import controller.AllocateGroundStationTimeController; import dao.*; import domain.*;
import java.time.*; import java.util.*;
public final class TestData {
 private TestData(){} public static AllocateGroundStationTimeController newController(){
  GroundStationDA gd=new GroundStationDA(); ContactRequestDA rd=new ContactRequestDA(); UniversityDA ud=new UniversityDA(); CreditTransactionDA td=new CreditTransactionDA(); SatelliteDA sd=new SatelliteDA(); PassDA pd=new PassDA(); ContactDAO cd=new ContactDAO();
  gd.save(new GroundStation("GS-01","Cairo Ground Station",4,true,set("UHF","VHF")));
  gd.save(new GroundStation("GS-02","Alexandria Ground Station",2,true,set("UHF")));
  gd.save(new GroundStation("GS-03","Test Band Station",1,true,set("S-BAND")));
  ud.save(new University("UNI-01","Nile University",600)); ud.save(new University("UNI-02","EUI",600));
  LocalDate today=LocalDate.now();
  sd.save(new Satellite("SAT-01","NileSat-1","UNI-01","SCIENCE",2,today.minusDays(20),set("UHF","S-BAND"),set("UHF")));
  sd.save(new Satellite("SAT-02","EUI-Cube","UNI-02","EDUCATION",3,today.minusDays(100),set("UHF"),set("UHF")));
  LocalDateTime start=today.plusDays(2).atTime(10,0);
  pd.save(new Pass("PASS-01","SAT-01","GS-01","UHF",start,start.plusMinutes(50),false));
  pd.save(new Pass("PASS-02","SAT-01","GS-02","UHF",start.plusHours(2),start.plusHours(2).plusMinutes(60),true));
  pd.save(new Pass("PASS-03","SAT-02","GS-01","UHF",start.plusHours(4),start.plusHours(4).plusMinutes(50),false));
  pd.save(new Pass("PASS-UNLICENSED","SAT-01","GS-03","S-BAND",start.plusHours(6),start.plusHours(6).plusMinutes(50),false));
  Pass missed=new Pass("PASS-OLD","SAT-01","GS-01","UHF",today.minusDays(2).atTime(9,0),today.minusDays(2).atTime(9,45),false); missed.setMissedDueToStationFailure(true); pd.save(missed);
  Pass expired=new Pass("PASS-EXPIRED","SAT-01","GS-01","UHF",today.minusDays(10).atTime(9,0),today.minusDays(10).atTime(9,45),false); expired.setMissedDueToStationFailure(true); pd.save(expired);
  rd.save(new Contact_Request("REQ-01","SAT-01",1,20)); rd.save(new Contact_Request("REQ-02","SAT-01",1,30)); rd.save(new Contact_Request("REQ-03","SAT-02",1,20)); rd.save(new Contact_Request("REQ-04","SAT-01",1,20));
  rd.linkPass("PASS-01","REQ-01");rd.linkPass("PASS-02","REQ-02");rd.linkPass("PASS-OLD","REQ-01");rd.linkPass("PASS-03","REQ-03");rd.linkPass("PASS-UNLICENSED","REQ-04");
  return new AllocateGroundStationTimeController(gd,rd,ud,td,sd,pd,cd);
 }
 private static Set<String> set(String...v){return new HashSet<>(Arrays.asList(v));}
}
