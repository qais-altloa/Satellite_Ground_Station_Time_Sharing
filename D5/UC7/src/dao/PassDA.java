package dao;
import domain.Pass; import java.util.*;
public class PassDA {private final Map<String,Pass> data=new LinkedHashMap<>(); public void save(Pass p){data.put(p.getPassId(),p);} public Pass findPass(String id){return data.get(id);} public List<Pass> findPasses(){return new ArrayList<>(data.values());}}
