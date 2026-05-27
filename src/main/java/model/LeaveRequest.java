package model;

import java.util.Date;
import java.sql.Timestamp;

public class LeaveRequest {
    private int leaveId;
    private int empId;
    private int leaveTypeId;
    private Date startDate;
    private Date endDate;
    private double days;
    private String reason;
    private String status;          // pending, approved, rejected, cancelled
    private Integer approvedByManager;
    private Date approvedDate;
    private String notes;
    private Timestamp createdAt;

    // Constructors
    public LeaveRequest() {}

    public LeaveRequest(int leaveId, int empId, int leaveTypeId, Date startDate, Date endDate,
                        double days, String reason, String status, Integer approvedByManager,
                        Date approvedDate, String notes, Timestamp createdAt) {
        this.leaveId = leaveId;
        this.empId = empId;
        this.leaveTypeId = leaveTypeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = days;
        this.reason = reason;
        this.status = status;
        this.approvedByManager = approvedByManager;
        this.approvedDate = approvedDate;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getLeaveId() {
        return leaveId;
    }

    public void setLeaveId(int leaveId) {
        this.leaveId = leaveId;
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public int getLeaveTypeId() {
        return leaveTypeId;
    }

    public void setLeaveTypeId(int leaveTypeId) {
        this.leaveTypeId = leaveTypeId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public double getDays() {
        return days;
    }

    public void setDays(double days) {
        this.days = days;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getApprovedByManager() {
        return approvedByManager;
    }

    public void setApprovedByManager(Integer approvedByManager) {
        this.approvedByManager = approvedByManager;
    }

    public Date getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(Date approvedDate) {
        this.approvedDate = approvedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}