package model;

import java.util.Date;
import java.sql.Time;

public class Attendance {
    private int attId;
    private int empId;
    private Date workDate;
    private Time checkIn;
    private Time checkOut;
    private boolean isLate;
    private boolean isAbsent;
    private int actualWorkingHours;   // computed column, persisted

    public Attendance() {}

    // getters/setters
    public int getAttId() { return attId; }
    public void setAttId(int attId) { this.attId = attId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public Date getWorkDate() { return workDate; }
    public void setWorkDate(Date workDate) { this.workDate = workDate; }
    public Time getCheckIn() { return checkIn; }
    public void setCheckIn(Time checkIn) { this.checkIn = checkIn; }
    public Time getCheckOut() { return checkOut; }
    public void setCheckOut(Time checkOut) { this.checkOut = checkOut; }
    public boolean isLate() { return isLate; }
    public void setLate(boolean late) { isLate = late; }
    public boolean isAbsent() { return isAbsent; }
    public void setAbsent(boolean absent) { isAbsent = absent; }
    public int getActualWorkingHours() { return actualWorkingHours; }
    public void setActualWorkingHours(int actualWorkingHours) { this.actualWorkingHours = actualWorkingHours; }
}