package model;

import java.math.BigDecimal;
import java.util.Date;

public class SalaryIncreaseRequest {
    private int reqId;
    private int empId;
    private int requestedByManager;
    private Date requestedDate;
    private BigDecimal currentSalary;
    private BigDecimal proposedSalary;
    private String kpiReference;
    private String status;   // pending, approved, rejected
    private Integer approvedByHr;
    private Date approvedDate;

    public SalaryIncreaseRequest() {}

    // getters/setters
    public int getReqId() { return reqId; }
    public void setReqId(int reqId) { this.reqId = reqId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public int getRequestedByManager() { return requestedByManager; }
    public void setRequestedByManager(int requestedByManager) { this.requestedByManager = requestedByManager; }
    public Date getRequestedDate() { return requestedDate; }
    public void setRequestedDate(Date requestedDate) { this.requestedDate = requestedDate; }
    public BigDecimal getCurrentSalary() { return currentSalary; }
    public void setCurrentSalary(BigDecimal currentSalary) { this.currentSalary = currentSalary; }
    public BigDecimal getProposedSalary() { return proposedSalary; }
    public void setProposedSalary(BigDecimal proposedSalary) { this.proposedSalary = proposedSalary; }
    public String getKpiReference() { return kpiReference; }
    public void setKpiReference(String kpiReference) { this.kpiReference = kpiReference; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getApprovedByHr() { return approvedByHr; }
    public void setApprovedByHr(Integer approvedByHr) { this.approvedByHr = approvedByHr; }
    public Date getApprovedDate() { return approvedDate; }
    public void setApprovedDate(Date approvedDate) { this.approvedDate = approvedDate; }
}