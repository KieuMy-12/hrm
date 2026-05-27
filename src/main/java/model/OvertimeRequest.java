package model;

import java.util.Date;
import java.sql.Timestamp;

public class OvertimeRequest {
    private int otId;
    private int empId;
    private Date otDate;
    private double hours;
    private String reason;
    private String status;   // pending, approved, rejected
    private Integer approvedByManager;
    private Date approvedDate;
    private Timestamp createdAt;

    public OvertimeRequest() {}

    // getters/setters
    public int getOtId() { return otId; }
    public void setOtId(int otId) { this.otId = otId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public Date getOtDate() { return otDate; }
    public void setOtDate(Date otDate) { this.otDate = otDate; }
    public double getHours() { return hours; }
    public void setHours(double hours) { this.hours = hours; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getApprovedByManager() { return approvedByManager; }
    public void setApprovedByManager(Integer approvedByManager) { this.approvedByManager = approvedByManager; }
    public Date getApprovedDate() { return approvedDate; }
    public void setApprovedDate(Date approvedDate) { this.approvedDate = approvedDate; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}