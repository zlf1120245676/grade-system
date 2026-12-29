package com.example.grade.mapper;

import com.example.grade.entity.Enrollment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface EnrollmentMapper {

    /** 教师成绩录入花名册（含学生信息与已有成绩）。 */
    @Select("""
            SELECT e.id AS enrollmentId, e.student_id AS studentId,
                   s.student_no AS studentNo, s.name AS studentName,
                   e.usual_score AS usualScore, e.exam_score AS examScore,
                   e.total_score AS totalScore, e.grade_point AS gradePoint,
                   e.grade_level AS gradeLevel
            FROM enrollment e
            LEFT JOIN student s ON e.student_id = s.id
            WHERE e.teaching_id = #{teachingId}
            ORDER BY s.student_no
            """)
    List<Map<String, Object>> rosterByTeaching(Long teachingId);

    @Select("SELECT * FROM enrollment WHERE id=#{id}")
    Enrollment findById(Long id);

    @Select("SELECT * FROM enrollment WHERE teaching_id=#{teachingId} AND student_id=#{studentId}")
    Enrollment findByTeachingAndStudent(@Param("teachingId") Long teachingId,
                                        @Param("studentId") Long studentId);

    @Select("SELECT COUNT(1) FROM enrollment WHERE teaching_id=#{teachingId}")
    long countByTeaching(Long teachingId);

    @Insert("INSERT INTO enrollment(teaching_id,student_id,select_time) " +
            "VALUES(#{teachingId},#{studentId},NOW())")
    int insert(@Param("teachingId") Long teachingId, @Param("studentId") Long studentId);

    @Delete("DELETE FROM enrollment WHERE id=#{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM enrollment WHERE teaching_id=#{teachingId}")
    int deleteByTeaching(Long teachingId);

    @Update("""
            UPDATE enrollment
            SET usual_score=#{usualScore}, exam_score=#{examScore},
                total_score=#{totalScore}, grade_point=#{gradePoint},
                grade_level=#{gradeLevel}, score_time=NOW()
            WHERE id=#{id}
            """)
    int updateScore(Enrollment enrollment);

    /** 学生个人成绩列表（仅已提交的课程对学生展示总评，未提交时 totalScore 为空由前端提示）。 */
    @Select("""
            SELECT e.id, t.id AS teachingId, t.semester, c.course_no AS courseNo,
                   c.course_name AS courseName, c.credit, c.course_type AS courseType,
                   te.name AS teacherName, cl.class_name AS className,
                   t.usual_weight AS usualWeight, t.exam_weight AS examWeight,
                   t.score_status AS scoreStatus,
                   e.usual_score AS usualScore, e.exam_score AS examScore,
                   e.total_score AS totalScore, e.grade_point AS gradePoint,
                   e.grade_level AS gradeLevel
            FROM enrollment e
            JOIN teaching t ON e.teaching_id = t.id
            JOIN course c ON t.course_id = c.id
            LEFT JOIN teacher te ON t.teacher_id = te.id
            LEFT JOIN clazz cl ON t.class_id = cl.id
            WHERE e.student_id = #{studentId}
            ORDER BY t.semester DESC, c.course_no
            """)
    List<Map<String, Object>> scoresByStudent(Long studentId);

    /** 学生已公布成绩的 GPA / 学分 / 平均分汇总。 */
    @Select("""
            SELECT COUNT(e.id) AS courseCount,
                   COALESCE(SUM(CASE WHEN e.total_score >= 60 THEN c.credit ELSE 0 END),0) AS earnedCredits,
                   COALESCE(ROUND(AVG(e.total_score),2),0) AS avgScore,
                   COALESCE(ROUND(SUM(e.grade_point * c.credit) / NULLIF(SUM(c.credit),0),2),0) AS gpa
            FROM enrollment e
            JOIN teaching t ON e.teaching_id = t.id
            JOIN course c ON t.course_id = c.id
            WHERE e.student_id = #{studentId}
              AND t.score_status = 1 AND e.total_score IS NOT NULL
            """)
    Map<String, Object> summaryByStudent(Long studentId);

    /** 某开课班的成绩分段分布。 */
    @Select("""
            SELECT
              SUM(CASE WHEN total_score >= 90 THEN 1 ELSE 0 END) AS excellent,
              SUM(CASE WHEN total_score >= 80 AND total_score < 90 THEN 1 ELSE 0 END) AS good,
              SUM(CASE WHEN total_score >= 70 AND total_score < 80 THEN 1 ELSE 0 END) AS medium,
              SUM(CASE WHEN total_score >= 60 AND total_score < 70 THEN 1 ELSE 0 END) AS pass,
              SUM(CASE WHEN total_score < 60 THEN 1 ELSE 0 END) AS fail,
              COUNT(total_score) AS entered
            FROM enrollment WHERE teaching_id=#{teachingId}
            """)
    Map<String, Object> distributionByTeaching(Long teachingId);
}
