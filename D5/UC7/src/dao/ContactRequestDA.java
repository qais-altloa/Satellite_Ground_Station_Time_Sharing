package dao;
import domain.*; import java.util.*;
public class ContactRequestDA {
    private final Map<String,Contact_Request> requests=new LinkedHashMap<>(); private final Map<String,String> passToRequest=new HashMap<>();
    public void save(Contact_Request r){requests.put(r.getRequestId(),r);} public void linkPass(String passId,String requestId){passToRequest.put(passId,requestId);}
    public List<Contact_Request> findPendingRequests(String period){List<Contact_Request> out=new ArrayList<>();for(Contact_Request r:requests.values())if(r.isAllocatable())out.add(r);return out;}
    public Contact_Request findContactRequestForPass(String passId){return requests.get(passToRequest.get(passId));}
    public Contact_Request findRequest(String id){return requests.get(id);}
}
