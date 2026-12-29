package com.example.grade.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Enrollment {
    private Long id;
    private Long teachingId;
    private Long studentId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
    private LocalDateTime selectTime;
    private LocalDateTime scoreTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTeachingId() { return teachingId; }
    public void setTeachingId(Long teachingId) { this.teachingId = teachingId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public BigDecimal getUsualScore() { return usualScore; }
    public void setUsualScore(BigDecimal usualScore) { this.usualScore = usualScore; }
    public BigDecimal getExamScore() { return examScore; }
    public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }
    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
    public BigDecimal getGradePoint() { return gradePoint; }
    public void setGradePoint(BigDecimal gradePoint) { this.gradePoint = gradePoint; }
    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }
    public LocalDateTime getSelectTime() { return selectTime; }
    public void setSelectTime(LocalDateTime selectTime) { this.selectTime = selectTime; }
    public LocalDateTime getScoreTime() { return scoreTime; }
    public void setScoreTime(LocalDateTime scoreTime) { this.scoreTime = scoreTime; }
}
