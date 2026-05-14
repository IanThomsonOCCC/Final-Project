import java.io.Serializable;

public class OCCCPerson extends RegisteredPerson  implements Serializable  {

    private String studentID;

    public OCCCPerson(RegisteredPerson p, String studentID) throws InvalidOCCCDateException {
        super(p);
        this.studentID = studentID;
    }

    public OCCCPerson(OCCCPerson p) throws InvalidOCCCDateException {
        this(p, p.studentID);
    }

    public String getStudentID() { return studentID; }

    public boolean equals(OCCCPerson p) {
        return super.equals(p) && this.studentID.equals(p.studentID);
    }

    public boolean equals(RegisteredPerson p) {
        return super.equals(p);
    }

    public boolean equals(Person p) {
        return super.equals(p);
    }

    public String toString() {
        return super.toString() + " {" + studentID + "}";
    }
}