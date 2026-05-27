package model;

import java.math.BigDecimal;
import java.sql.Date;
import  java.sql.Timestamp;


public class Position {
    private int posId;
    private String posName;
    private BigDecimal baseSalary;
    private int employeeCount;
    private Date createdAt;


    public Position() {}

    public Position(int posId, String posName, BigDecimal baseSalary, Integer employeeCount, Date createdAt) {
        this.posId = posId;
        this.posName = posName;
        this.baseSalary = baseSalary;
        this.employeeCount = employeeCount;
        this.createdAt = createdAt;
    }

    // getters/setters
    public int getPosId() { return posId; }
    public void setPosId(int posId) { this.posId = posId; }
    public String getPosName() { return posName; }
    public void setPosName(String posName) { this.posName = posName; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
    }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}