package dao;
import domain.Satellite; import java.util.*;
public class SatelliteDA {private final Map<String,Satellite> data=new LinkedHashMap<>(); public void save(Satellite s){data.put(s.getSatelliteId(),s);} public Satellite findSatellite(String missionId){return data.get(missionId);} public List<Satellite> findSatellites(){return new ArrayList<>(data.values());}}
