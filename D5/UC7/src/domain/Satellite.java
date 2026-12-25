package domain;

import java.time.LocalDate;
import java.util.*;

public class Satellite {
    private final String satelliteId, name, universityId, missionType;
    private final int missionPriority;
    private final LocalDate launchDate;
    private final Set<String> supportedBands;
    private final Set<String> licensedBands;
    public Satellite(String id,String name,String universityId,String missionType,int priority,LocalDate launchDate,Set<String> supportedBands,Set<String> licensedBands){
        this.satelliteId=id;this.name=name;this.universityId=universityId;this.missionType=missionType;this.missionPriority=priority;this.launchDate=launchDate;
        this.supportedBands=new HashSet<>(supportedBands);this.licensedBands=new HashSet<>(licensedBands);
    }
    public String getSatelliteId(){return satelliteId;} public String getName(){return name;} public String getUniversityId(){return universityId;}
    public String getMissionType(){return missionType;} public int getMissionPriority(){return missionPriority;} public LocalDate getLaunchDate(){return launchDate;}
    public boolean supportsBand(String band){return supportedBands.contains(band);}
    public boolean hasValidLicense(String band, LocalDate date){return supportedBands.contains(band)&&licensedBands.contains(band);}
    public boolean isNewScienceMission(LocalDate date){return "SCIENCE".equalsIgnoreCase(missionType)&&!date.isBefore(launchDate)&&date.isBefore(launchDate.plusDays(30));}
}
