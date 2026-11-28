/**
 * Model class representing a Student record in CampusERP.
 * Demonstrates encapsulation using private fields, constructors,
 * getters/setters, and toString() method overriding.
 */
public class Student {

    private int studentId;
    private String rollNumber;
    private String name;
    private String department;
    private int semester;

    /**
     * Default constructor.
     */
    public Student() {
    }

    /**
     * Parameterized constructor for creating a Student with all fields.
     */
    public Student(int studentId, String rollNumber, String name, String department, int semester) {
        this.studentId = studentId;
        this.rollNumber = rollNumber;
        this.name = name;
        this.department = department;
        this.semester = semester;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    /**
     * Returns a readable label used in JList and JComboBox controls.
     */
    public String toString() {
        return rollNumber + " - " + name + " (" + department + ", Sem " + semester + ")";
    }
}
