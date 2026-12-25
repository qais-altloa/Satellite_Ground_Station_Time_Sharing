package controller;

import dao.*;
import domain.*;
import java.time.*;
import java.util.*;

/** Coordinates UC7: overview, mission selection, contact allocation, replacement and confirmation. */
public class AllocateGroundStationTimeController {
    private final GroundStationDA groundStationDA; private final ContactRequestDA contactRequestDA;
    private final UniversityDA universityDA; private final CreditTransactionDA creditTransactionDA;
    private final SatelliteDA satelliteDA; private final PassDA passDA; private final ContactDAO contactDAO;
    private final List<Contact> pendingAllocations=new ArrayList<>();
    private final Set<String> replacementPassesHandled=new HashSet<>();
    private final Set<String> freeContactIds=new HashSet<>();
    private String selectedUniversityId, selectedMissionId, selectedPeriod;
    private int freePassesUsedInSession;

    public AllocateGroundStationTimeController(){this(new GroundStationDA(),new ContactRequestDA(),new UniversityDA(),new CreditTransactionDA(),new SatelliteDA(),new PassDA(),new ContactDAO());}
    public AllocateGroundStationTimeController(GroundStationDA g,ContactRequestDA r,UniversityDA u,CreditTransactionDA c,SatelliteDA s,PassDA p,ContactDAO contacts){
        groundStationDA=g;contactRequestDA=r;universityDA=u;creditTransactionDA=c;satelliteDA=s;passDA=p;contactDAO=contacts;
    }
    public List<GroundStation> requestAllocationOverview(String period){selectedPeriod=period;return groundStationDA.findStationCapacity(period);}
    public List<Contact_Request> getPendingRequests(){return contactRequestDA.findPendingRequests(selectedPeriod);}
    public List<University> getUniversities(){return universityDA.findUniversities();}
    public List<Credit_Transaction> getPeriodTransactions(){return creditTransactionDA.findCreditTransactions(selectedPeriod);}

    public CreditSummary selectMission(String universityID,String missionID){
        University university=universityDA.findUniversity(universityID); Satellite satellite=satelliteDA.findSatellite(missionID);
        if(university==null)throw new IllegalArgumentException("University "+universityID+" was not found");
        if(satellite==null)throw new IllegalArgumentException("Mission "+missionID+" was not found");
        if(!satellite.getUniversityId().equals(universityID))throw new IllegalArgumentException("The selected mission does not belong to this university");
        selectedUniversityId=universityID;selectedMissionId=missionID;freePassesUsedInSession=0;
        return calculateCreditSummary(creditTransactionDA.findTransactionsByUniversity(universityID));
    }
    public CreditSummary calculateCreditSummary(List<Credit_Transaction> transactions){
        requireMission(); University u=universityDA.findUniversity(selectedUniversityId); Satellite s=satelliteDA.findSatellite(selectedMissionId);
        int used=0,freeUsed=0; for(Credit_Transaction t:transactions){if(t.getDate().getYear()==yearOfPeriod()){if(t.isCharge())used+=t.getAmount();if(t.getType()==Credit_Transaction.Type.FREE_PASS&&selectedMissionId.equals(t.getMissionId()))freeUsed++;}}
        for(Contact c:pendingAllocations)if(c.getSatelliteId().equals(selectedMissionId)&&!c.isReplacement()){
            // Pending charges are reflected before confirmation
            if(!freeContactIds.contains(c.getContactId()))used+=c.getDurationMinutes();else freeUsed++;
        }
        int freeAllowance=s.isNewScienceMission(LocalDate.now())?50:0;
        int freeRemaining=Math.max(0,freeAllowance-freeUsed);
        int owed=0; for(Pass p:passDA.findPasses())if(p.getSatelliteId().equals(selectedMissionId)&&p.isMissedDueToStationFailure()&&!p.isReplacementAllocated())owed++;
        return new CreditSummary(used,Math.max(0,u.getAnnualCreditAllowance()-used),freeRemaining,owed);
    }
    private boolean isFreePassContact(Contact c){for(Credit_Transaction t:creditTransactionDA.findTransactionsByUniversity(selectedUniversityId))if(c.getContactId().equals(t.getContactId())&&t.getType()==Credit_Transaction.Type.FREE_PASS)return true;return false;}
    private int yearOfPeriod(){try{return Integer.parseInt(selectedPeriod.substring(0,4));}catch(Exception e){return LocalDate.now().getYear();}}

    public Contact allocateStationTime(String missionID,String stationID,String passID,int durationMinutes){
        if(selectedMissionId==null)throw new IllegalStateException("Select a university and mission first");
        if(!selectedMissionId.equals(missionID))throw new IllegalArgumentException("The mission does not match the selected mission");
        Satellite satellite=satelliteDA.findSatellite(missionID); GroundStation station=groundStationDA.findGroundStation(stationID); Pass pass=passDA.findPass(passID);
        if(station==null)throw new IllegalArgumentException("Ground station was not found"); if(pass==null)throw new IllegalArgumentException("Pass was not found");
        Contact_Request request=contactRequestDA.findContactRequestForPass(passID);
        if(request==null)throw new IllegalStateException("No contact request is associated with this pass");
        if(!request.isAllocatable())throw new IllegalStateException("The contact request is not allocatable");
        if(!request.getSatelliteId().equals(missionID)||!pass.getSatelliteId().equals(missionID))throw new IllegalStateException("The pass and request do not belong to the selected mission");
        if(!station.getStationId().equals(pass.getStationId()))throw new IllegalStateException("The selected station is not assigned to this pass");
        if(!station.isAvailable())throw new IllegalStateException("The selected ground station is unavailable");
        if(pass.isAllocated())throw new IllegalStateException("This pass has already been allocated");
        if(durationMinutes<=0||durationMinutes>pass.getDurationMinutes()||durationMinutes<request.getMinDurationMinutes())throw new IllegalArgumentException("Duration must meet the request minimum and fit within the pass");
        if(!station.supportsBand(pass.getFrequencyBand())||!satellite.supportsBand(pass.getFrequencyBand()))throw new IllegalStateException("The station and satellite are not frequency-compatible");
        if(!satellite.hasValidLicense(pass.getFrequencyBand(),pass.getStartTime().toLocalDate()))throw new IllegalStateException("No valid frequency license exists for the pass date");
        List<Credit_Transaction> tx=creditTransactionDA.findTransactionsByUniversity(selectedUniversityId); CreditSummary summary=calculateCreditSummary(tx);
        boolean useFree=satellite.isNewScienceMission(pass.getStartTime().toLocalDate()) && summary.getFreePassesRemaining()>0;
        if(!useFree&&summary.getRemainingCredits()<durationMinutes)throw new IllegalStateException("The university does not have enough credits for this allocation");
        Contact contact=contactDAO.create(request.getRequestId(),missionID,stationID,passID,pass.getStartTime(),pass.getStartTime().plusMinutes(durationMinutes),durationMinutes,false);
        pendingAllocations.add(contact);pass.markAllocated();
        if(useFree){freePassesUsedInSession++;freeContactIds.add(contact.getContactId());}
        return contact;
    }
    public Contact allocateReplacementPass(String missionID,String missedPassID){
        if(selectedMissionId==null)throw new IllegalStateException("Select a university and mission first");
        if(!selectedMissionId.equals(missionID))throw new IllegalArgumentException("The mission does not match the selected mission");
        Pass missed=passDA.findPass(missedPassID); if(missed==null)throw new IllegalArgumentException("Missed pass was not found");
        if(!missed.getSatelliteId().equals(missionID))throw new IllegalArgumentException("The missed pass belongs to another mission");
        if(!missed.isMissedDueToStationFailure())throw new IllegalStateException("Replacement is allowed only when the pass was missed because of station failure");
        if(missed.isReplacementAllocated()||replacementPassesHandled.contains(missedPassID))throw new IllegalStateException("A replacement has already been allocated for this missed pass");
        if(LocalDate.now().isAfter(missed.getPassDate().plusDays(7)))throw new IllegalStateException("The seven-day replacement period has expired");
        // The UC7 UI supplies the mission and failed pass only; the replacement obligation is recorded against that pass.
        Contact replacement=contactDAO.create("REPLACEMENT-"+missedPassID,missionID,missed.getStationId(),missedPassID,missed.getStartTime(),missed.getEndTime(),0,true);
        pendingAllocations.add(replacement); missed.markReplacementAllocated(); replacementPassesHandled.add(missedPassID); return replacement;
    }
    public AllocationSummary confirmAllocation(){
        if(pendingAllocations.isEmpty())throw new IllegalStateException("There are no allocations to confirm");
        for(Contact c:pendingAllocations){if(!c.isReplacement()){
            boolean free=freeContactIds.contains(c.getContactId()); Credit_Transaction.Type type=free?Credit_Transaction.Type.FREE_PASS:Credit_Transaction.Type.ALLOCATION_CHARGE;
            int amount=free?0:c.getDurationMinutes();
            creditTransactionDA.save(new Credit_Transaction("TX-"+UUID.randomUUID(),selectedUniversityId,selectedMissionId,c.getContactId(),type,amount,LocalDate.now()));
        }}
        List<Contact> confirmedContacts=new ArrayList<>(pendingAllocations);
        pendingAllocations.clear();freeContactIds.clear();freePassesUsedInSession=0;
        CreditSummary cs=calculateCreditSummary(creditTransactionDA.findTransactionsByUniversity(selectedUniversityId));
        AllocationSummary summary=new AllocationSummary(confirmedContacts,cs.getUsedCredits(),cs.getRemainingCredits(),cs.getFreePassesRemaining(),cs.getReplacementPassesOwed());
        return summary;
    }
    public List<GroundStation> findStationCapacity(String period){return groundStationDA.findStationCapacity(period);} public GroundStation findGroundStation(String id){return groundStationDA.findGroundStation(id);}
    public List<Contact_Request> findPendingRequests(String period){return contactRequestDA.findPendingRequests(period);} public Contact_Request findContactRequestForPass(String id){return contactRequestDA.findContactRequestForPass(id);}
    public List<University> findUniversities(){return universityDA.findUniversities();} public University findUniversity(String id){return universityDA.findUniversity(id);}
    public List<Credit_Transaction> findCreditTransactions(String period){return creditTransactionDA.findCreditTransactions(period);} public List<Credit_Transaction> findTransactionsByUniversity(String id){return creditTransactionDA.findTransactionsByUniversity(id);}
    public Satellite findSatellite(String id){return satelliteDA.findSatellite(id);} public List<Satellite> findAllSatellites(){return satelliteDA.findSatellites();} public Pass findPass(String id){return passDA.findPass(id);} public List<Pass> findAllPasses(){return passDA.findPasses();}
    public List<Contact> getPendingAllocations(){return new ArrayList<>(pendingAllocations);}
    private void requireMission(){if(selectedMissionId==null)throw new IllegalStateException("Select a university and mission first");}

    public static class CreditSummary {private final int usedCredits,remainingCredits,freePassesRemaining,replacementPassesOwed; public CreditSummary(int u,int r,int f,int o){usedCredits=u;remainingCredits=r;freePassesRemaining=f;replacementPassesOwed=o;} public int getUsedCredits(){return usedCredits;} public int getRemainingCredits(){return remainingCredits;} public int getFreePassesRemaining(){return freePassesRemaining;} public int getReplacementPassesOwed(){return replacementPassesOwed;}}
}
