package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.dto.ScoreSubmitRequest;
import com.example.grade.entity.Enrollment;
import com.example.grade.entity.Teaching;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.mapper.TeachingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 教师成绩录入、总评计算与提交锁定。
 */
@Service
public class ScoreService {

    private final TeachingMapper teachingMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final TeachingService teachingService;

    public ScoreService(TeachingMapper teachingMapper, EnrollmentMapper enrollmentMapper,
                        TeachingService teachingService) {
        this.teachingMapper = teachingMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.teachingService = teachingService;
    }

    @Transactional
    public void saveScores(Long teacherUserId, Long teachingId, ScoreSubmitRequest request) {
        Long teacherId = teachingService.currentTeacherId(teacherUserId);
        Teaching teaching = teachingMapper.getById(teachingId);
        if (teaching == null) {
            throw new BusinessException("开课记录不存在");
        }
        if (!teaching.getTeacherId().equals(teacherId)) {
            throw new BusinessException(403, "只能录入本人授课课程的成绩");
        }
        if (teaching.getScoreStatus() != null && teaching.getScoreStatus() == 1) {
            throw new BusinessException("成绩已提交并锁定，不能重复录入");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("没有需要保存的成绩数据");
        }

        int uw = teaching.getUsualWeight();
        int ew = teaching.getExamWeight();

        for (ScoreSubmitRequest.Item item : request.getItems()) {
            if (item.getEnrollmentId() == null) {
                continue;
            }
            BigDecimal usual = item.getUsualScore();
            BigDecimal exam = item.getExamScore();
            // 两项都为空表示该生尚未录入，跳过
            if (usual == null && exam == null) {
                continue;
            }
            if (usual == null || exam == null) {
                throw new BusinessException("平时成绩和期末成绩必须同时填写");
            }
            validateRange(usual, "平时成绩");
            validateRange(exam, "期末成绩");

            Enrollment enrollment = enrollmentMapper.findById(item.getEnrollmentId());
            if (enrollment == null || !enrollment.getTeachingId().equals(teachingId)) {
                throw new BusinessException("成绩记录与开课班不匹配");
            }

            BigDecimal total = usual.multiply(BigDecimal.valueOf(uw))
                    .add(exam.multiply(BigDecimal.valueOf(ew)))
                    .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);

            enrollment.setUsualScore(usual);
            enrollment.setExamScore(exam);
            enrollment.setTotalScore(total);
            enrollment.setGradePoint(gradePoint(total));
            enrollment.setGradeLevel(gradeLevel(total));
            enrollmentMapper.updateScore(enrollment);
        }

        if (Boolean.TRUE.equals(request.getSubmit())) {
            teachingMapper.updateScoreStatus(teachingId, 1);
        }
    }

    private void validateRange(BigDecimal score, String label) {
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException(label + "必须在 0~100 之间");
        }
    }

    /** 百分制转 4.0 制绩点。 */
    public static BigDecimal gradePoint(BigDecimal score) {
        double s = score.doubleValue();
        double gp;
        if (s >= 90) gp = 4.0;
        else if (s >= 85) gp = 3.7;
        else if (s >= 82) gp = 3.3;
        else if (s >= 78) gp = 3.0;
        else if (s >= 75) gp = 2.7;
        else if (s >= 72) gp = 2.3;
        else if (s >= 68) gp = 2.0;
        else if (s >= 64) gp = 1.5;
        else if (s >= 60) gp = 1.0;
        else gp = 0.0;
        return BigDecimal.valueOf(gp).setScale(2, RoundingMode.HALF_UP);
    }

    public static String gradeLevel(BigDecimal score) {
        double s = score.doubleValue();
        if (s >= 90) return "优秀";
        if (s >= 80) return "良好";
        if (s >= 70) return "中等";
        if (s >= 60) return "及格";
        return "不及格";
    }
}
