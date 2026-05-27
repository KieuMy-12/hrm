package model;

import java.sql.Timestamp;

public class Department {
    private int deptId;
    private String deptName;
    private Integer managerId;  // có thể null
    private Timestamp createdAt;
    private int employeeCount;
    private String managerName;

    public Department() {}

    public Department(int deptId, String deptName, Integer managerId, Timestamp createdAt, int employeeCount, String managerName) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.managerId = managerId;
        this.createdAt = createdAt;
        this.employeeCount = employeeCount;
        this.managerName =  managerName;
    }

    // getters/setters
    public int getDeptId() { return deptId; }
    public void setDeptId(int deptId) { this.deptId = deptId; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public Integer getManagerId() { return managerId; }
    public void setManagerId(Integer managerId) { this.managerId = managerId; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getEmployeeCount() { return employeeCount; }
    public void setEmployeeCount(int employeeCount) { this.employeeCount = employeeCount; }
    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }
}