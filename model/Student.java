package model;

public class Student extends User {
    private String supervisorName;
    private String submissionId;

    public Student(String name, String email) {
        super(name, email, "Student");
    }

    public Student(String id, String name, String email) {
        super(id, name, email, "Student");
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }
}
