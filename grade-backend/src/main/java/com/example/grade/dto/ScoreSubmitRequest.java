package com.example.grade.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教师成绩保存/提交请求。
 */
public class ScoreSubmitRequest {

    /** true 表示提交并锁定成绩，false 表示仅保存草稿。 */
    private Boolean submit;

    private List<Item> items;

    public Boolean getSubmit() { return submit; }
    public void setSubmit(Boolean submit) { this.submit = submit; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }

    public static class Item {
        private Long enrollmentId;
        private BigDecimal usualScore;
        private BigDecimal examScore;

        public Long getEnrollmentId() { return enrollmentId; }
        public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
        public BigDecimal getUsualScore() { return usualScore; }
        public void setUsualScore(BigDecimal usualScore) { this.usualScore = usualScore; }
        public BigDecimal getExamScore() { return examScore; }
        public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }
    }
}
