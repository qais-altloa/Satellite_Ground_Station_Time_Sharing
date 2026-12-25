package dao;
import domain.Credit_Transaction; import java.util.*;
public class CreditTransactionDA {private final List<Credit_Transaction> data=new ArrayList<>(); public void save(Credit_Transaction t){data.add(t);} public List<Credit_Transaction> findCreditTransactions(String period){return new ArrayList<>(data);} public List<Credit_Transaction> findTransactionsByUniversity(String id){List<Credit_Transaction> r=new ArrayList<>();for(Credit_Transaction t:data)if(t.getUniversityId().equals(id))r.add(t);return r;}}
