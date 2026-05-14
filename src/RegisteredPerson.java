import java.io.Serializable;

public class RegisteredPerson extends Person  implements Serializable  {

    private String govID;

    public RegisteredPerson(String firstName, String lastName,
                            OCCCDate dob, String govID) {
        super(firstName, lastName, dob);
        this.govID = govID;
    }

    public RegisteredPerson(Person p, String govID) throws InvalidOCCCDateException {
        super(p);
        this.govID = govID;
    }

    public RegisteredPerson(RegisteredPerson p) throws InvalidOCCCDateException {
        this(p, p.govID);
    }

    public String getGovernmentID() { return govID; }

    public boolean equals(RegisteredPerson p) {
        return super.equals(p) && this.govID.equals(p.govID);
    }

    public boolean equals(Person p) {
        return super.equals(p);
    }

    public String toString() {
        return super.toString() + " [" + govID + "]";
    }
}