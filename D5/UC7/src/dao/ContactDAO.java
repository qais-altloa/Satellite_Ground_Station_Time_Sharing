package dao;
import domain.Contact; import java.util.*;
public class ContactDAO {private final List<Contact> data=new ArrayList<>(); private int nextId=1; public Contact create(String req,String sat,String station,String pass,java.time.LocalDateTime start,java.time.LocalDateTime end,int minutes,boolean replacement){Contact c=new Contact("CT-"+(nextId++),req,sat,station,pass,start,end,minutes,replacement);data.add(c);return c;} public List<Contact> findAll(){return new ArrayList<>(data);} }
