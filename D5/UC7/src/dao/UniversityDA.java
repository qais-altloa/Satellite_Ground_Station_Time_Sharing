package dao;
import domain.University; import java.util.*;
public class UniversityDA {private final Map<String,University> data=new LinkedHashMap<>(); public void save(University u){data.put(u.getUniversityId(),u);} public List<University> findUniversities(){return new ArrayList<>(data.values());} public University findUniversity(String id){return data.get(id);}}
