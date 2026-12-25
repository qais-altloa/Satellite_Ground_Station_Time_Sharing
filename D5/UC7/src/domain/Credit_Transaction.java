package domain;
import java.time.LocalDate;
public class Credit_Transaction {
    public enum Type { ALLOCATION_CHARGE, FREE_PASS, REPLACEMENT_CREDIT }
    private final String transactionId,universityId,missionId,contactId; private final Type type; private final int amount; private final LocalDate date;
    public Credit_Transaction(String id,String universityId,String missionId,String contactId,Type type,int amount,LocalDate date){this.transactionId=id;this.universityId=universityId;this.missionId=missionId;this.contactId=contactId;this.type=type;this.amount=amount;this.date=date;}
    public String getTransactionId(){return transactionId;} public String getUniversityId(){return universityId;} public String getMissionId(){return missionId;} public String getContactId(){return contactId;} public Type getType(){return type;} public int getAmount(){return amount;} public LocalDate getDate(){return date;}
    public boolean isCharge(){return type==Type.ALLOCATION_CHARGE;}
}
