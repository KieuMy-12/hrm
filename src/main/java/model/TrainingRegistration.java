package model;

import java.util.Date;

public class TrainingRegistration {
    private int regId;
    private int courseId;
    private int empId;
    private Date registrationDate;
    private boolean completionStatus;
    private Date completionDate;   // có thể null

    public TrainingRegistration() {}

    // getters/setters
    public int getRegId() { return regId; }
    public void setRegId(int regId) { this.regId = regId; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public Date getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(Date registrationDate) { this.registrationDate = registrationDate; }
    public boolean isCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(boolean completionStatus) { this.completionStatus = completionStatus; }
    public Date getCompletionDate() { return completionDate; }
    public void setCompletionDate(Date completionDate) { this.completionDate = completionDate; }
}