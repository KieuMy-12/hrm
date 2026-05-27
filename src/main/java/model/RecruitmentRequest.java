package model;

import java.util.Date;

public class RecruitmentRequest {
    private int requestId;
    private int managerId;
    private int positionId;
    private int departmentId;
    private String reason;
    private String status;   // pending, approved, rejected
    private Date createdDate;
    private Integer approvedByHr;
    private Date approvedDate;

    private String managerName;
    private String positionName;
    private String departmentName;

    public RecruitmentRequest() {}

    // getters/setters
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }
    public int getManagerId() { return managerId; }
    public void setManagerId(int managerId) { this.managerId = managerId; }
    public int getPositionId() { return positionId; }
    public void setPositionId(int positionId) { this.positionId = positionId; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    public Integer getApprovedByHr() { return approvedByHr; }
    public void setApprovedByHr(Integer approvedByHr) { this.approvedByHr = approvedByHr; }
    public Date getApprovedDate() { return approvedDate; }
    public void setApprovedDate(Date approvedDate) { this.approvedDate = approvedDate; }

    public String getmanagerName() { return managerName; }
    public void setmanagerName(String managerName) { this.managerName = managerName; }
    public String getpositionName() { return positionName; }
    public void setpositionName(String positionName) { this.positionName = positionName; }
    public String getdepartmentName() { return departmentName; }
    public void setdepartmentName(String departmentName) { this.departmentName = departmentName; }

}