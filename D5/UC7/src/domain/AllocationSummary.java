package domain;
import java.util.*;
public class AllocationSummary {
    private final List<Contact> contacts; private final int usedCredits,remainingCredits,freePassesRemaining,replacementPassesOwed;
    public AllocationSummary(List<Contact> contacts,int used,int remaining,int free,int owed){this.contacts=Collections.unmodifiableList(new ArrayList<>(contacts));this.usedCredits=used;this.remainingCredits=remaining;this.freePassesRemaining=free;this.replacementPassesOwed=owed;}
    public List<Contact> getContacts(){return contacts;} public int getUsedCredits(){return usedCredits;} public int getRemainingCredits(){return remainingCredits;} public int getFreePassesRemaining(){return freePassesRemaining;} public int getReplacementPassesOwed(){return replacementPassesOwed;}
}
