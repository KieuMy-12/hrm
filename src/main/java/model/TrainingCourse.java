package model;

import java.util.Date;

public class TrainingCourse {
    private int courseId;
    private String courseName;
    private String description;
    private Date startDate;
    private Date endDate;
    private Integer maxParticipants;
    private String status;   // upcoming, ongoing, completed, cancelled
    private int createdByHr;

    // Thêm thuộc tính tạm thời (không có trong DB)
    private int enrolledCount;  // số lượng đã đăng ký

    public TrainingCourse() {}

    // Getters and Setters
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCreatedByHr() { return createdByHr; }
    public void setCreatedByHr(int createdByHr) { this.createdByHr = createdByHr; }

    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }
}