package domain;

public class University {
    private final String universityId, name;
    private final int annualCreditAllowance;
    public University(String id, String name, int allowance) {
        this.universityId=id; this.name=name; this.annualCreditAllowance=allowance;
    }
    public String getUniversityId(){return universityId;}
    public String getName(){return name;}
    public int getAnnualCreditAllowance(){return annualCreditAllowance;}
}
