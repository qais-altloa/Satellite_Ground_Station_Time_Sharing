package domain;
public class Contact_Request {
    private final String requestId,satelliteId; private final int minPassesPerDay,minDurationMinutes; private boolean allocatable;
    public Contact_Request(String id,String satelliteId,int minPasses,int minDuration){this.requestId=id;this.satelliteId=satelliteId;this.minPassesPerDay=minPasses;this.minDurationMinutes=minDuration;this.allocatable=true;}
    public String getRequestId(){return requestId;} public String getSatelliteId(){return satelliteId;} public int getMinPassesPerDay(){return minPassesPerDay;} public int getMinDurationMinutes(){return minDurationMinutes;}
    public boolean isAllocatable(){return allocatable;} public void setAllocatable(boolean v){allocatable=v;}
}
