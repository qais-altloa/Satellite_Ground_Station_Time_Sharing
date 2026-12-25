package dao;
import domain.GroundStation; import java.util.*;
public class GroundStationDA {
    private final Map<String,GroundStation> stations=new LinkedHashMap<>();
    public void save(GroundStation s){stations.put(s.getStationId(),s);} public List<GroundStation> findStationCapacity(String period){return new ArrayList<>(stations.values());}
    public GroundStation findGroundStation(String id){return stations.get(id);}
}
