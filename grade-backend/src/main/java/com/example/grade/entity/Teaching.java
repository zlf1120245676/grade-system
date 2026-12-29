package com.example.grade.entity;

import java.time.LocalDateTime;

public class Teaching {
    private Long id;
    private Long courseId;
    private Long teacherId;
    private Long classId;
    private String semester;
    private String classroom;
    private String scheduleTime;
    private Integer capacity;
    private Integer usualWeight;
    private Integer examWeight;
    private Integer scoreStatus;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }
    public String getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(String scheduleTime) { this.scheduleTime = scheduleTime; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getUsualWeight() { return usualWeight; }
    public void setUsualWeight(Integer usualWeight) { this.usualWeight = usualWeight; }
    public Integer getExamWeight() { return examWeight; }
    public void setExamWeight(Integer examWeight) { this.examWeight = examWeight; }
    public Integer getScoreStatus() { return scoreStatus; }
    public void setScoreStatus(Integer scoreStatus) { this.scoreStatus = scoreStatus; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
