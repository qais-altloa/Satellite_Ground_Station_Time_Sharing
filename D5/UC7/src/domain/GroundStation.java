package domain;
import java.util.*;
public class GroundStation {
    private final String stationId,name; private final int capacity; private final boolean available; private final Set<String> supportedBands;
    public GroundStation(String id,String name,int capacity,boolean available,Set<String> bands){this.stationId=id;this.name=name;this.capacity=capacity;this.available=available;this.supportedBands=new HashSet<>(bands);}
    public String getStationId(){return stationId;} public String getName(){return name;} public int getCapacity(){return capacity;} public boolean isAvailable(){return available;}
    public boolean supportsBand(String band){return supportedBands.contains(band);}
}
