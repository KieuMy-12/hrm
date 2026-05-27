package model;

import java.math.BigDecimal;
import java.util.Date;

public class Payroll {
    private int payrollId;
    private int empId;
    private int month;
    private int year;
    private BigDecimal baseSalary;
    private BigDecimal overtimePay;
    private BigDecimal allowance;
    private BigDecimal bonus;
    private BigDecimal deduction;
    private BigDecimal totalNet;      // computed
    private String status;            // draft, approved, paid
    private Date calculatedDate;
    private Integer approvedByHr;

    public Payroll() {}

    // getters/setters
    public int getPayrollId() { return payrollId; }
    public void setPayrollId(int payrollId) { this.payrollId = payrollId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public BigDecimal getOvertimePay() { return overtimePay; }
    public void setOvertimePay(BigDecimal overtimePay) { this.overtimePay = overtimePay; }
    public BigDecimal getAllowance() { return allowance; }
    public void setAllowance(BigDecimal allowance) { this.allowance = allowance; }
    public BigDecimal getBonus() { return bonus; }
    public void setBonus(BigDecimal bonus) { this.bonus = bonus; }
    public BigDecimal getDeduction() { return deduction; }
    public void setDeduction(BigDecimal deduction) { this.deduction = deduction; }
    public BigDecimal getTotalNet() { return totalNet; }
    public void setTotalNet(BigDecimal totalNet) { this.totalNet = totalNet; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCalculatedDate() { return calculatedDate; }
    public void setCalculatedDate(Date calculatedDate) { this.calculatedDate = calculatedDate; }
    public Integer getApprovedByHr() { return approvedByHr; }
    public void setApprovedByHr(Integer approvedByHr) { this.approvedByHr = approvedByHr; }
}