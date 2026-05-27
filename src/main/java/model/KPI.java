package model;

import java.math.BigDecimal;
import java.util.Date;

public class KPI {
    private int kpiId;
    private int empId;
    private int month;
    private int year;
    private BigDecimal score;
    private String comments;
    private int managerId;
    private Date createdDate;

    public KPI() {}

    // getters/setters
    public int getKpiId() { return kpiId; }
    public void setKpiId(int kpiId) { this.kpiId = kpiId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public int getManagerId() { return managerId; }
    public void setManagerId(int managerId) { this.managerId = managerId; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}