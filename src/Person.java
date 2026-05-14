import java.io.Serializable;

public class Person implements Serializable {

    private String firstName;
    private String lastName;
    private OCCCDate dob;

    public Person(String firstName, String lastName) throws InvalidOCCCDateException {
        this(firstName, lastName, new OCCCDate());
    }

    public Person(String firstName, String lastName, OCCCDate dob) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
    }

    public Person(Person p) throws InvalidOCCCDateException {
        this(p.firstName, p.lastName, p.dob);
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public OCCCDate getDOB() { return dob; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setLastName(OCCCDate dob) { this.dob = dob; }

    protected String getClassIdentity() {
        return this.getClass().getSimpleName();
    }

    public void eat() { System.out.println(getClassIdentity() + " is eating..."); }
    public void sleep() { System.out.println(getClassIdentity() + " is sleeping..."); }
    public void play() { System.out.println(getClassIdentity() + " is playing..."); }
    public void run() { System.out.println(getClassIdentity() + " is running..."); }

    public boolean equals(Person p) {
        return this.firstName.equalsIgnoreCase(p.firstName) &&
               this.lastName.equalsIgnoreCase(p.lastName);
    }

    public String toString() {
        return lastName + ", " + firstName + ", " + dob;
    }
}