package com.example.grade.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学业风险预警统计。
 *
 * <p>预警只统计教师已提交（score_status=1）且已有总评的成绩。
 * 风险规则：不及格、60-69 分低分、期末明显低于平时（平时-期末 &gt;= 15 且期末 &lt; 70）。</p>
 */
@Mapper
public interface WarningMapper {

    String RISK_CTE = """
            WITH course_risk AS (
                SELECT e.student_id AS studentId,
                       c.course_name AS courseName,
                       e.total_score AS totalScore,
                       e.usual_score AS usualScore,
                       e.exam_score AS examScore,
                       CASE WHEN e.total_score &lt; 60 THEN 1 ELSE 0 END AS failFlag,
                       CASE WHEN e.total_score &gt;= 60 AND e.total_score &lt; 70 THEN 1 ELSE 0 END AS lowFlag,
                       CASE WHEN e.usual_score - e.exam_score &gt;= 15 AND e.exam_score &lt; 70
                            THEN 1 ELSE 0 END AS dropFlag,
                       CASE WHEN e.total_score &lt; 60
                                 OR (e.total_score &gt;= 60 AND e.total_score &lt; 70)
                                 OR (e.usual_score - e.exam_score &gt;= 15 AND e.exam_score &lt; 70)
                            THEN 1 ELSE 0 END AS riskFlag
                FROM enrollment e
                JOIN teaching t ON e.teaching_id = t.id
                JOIN course c ON t.course_id = c.id
                WHERE t.score_status = 1
                  AND e.total_score IS NOT NULL
                  AND (#{semester} IS NULL OR t.semester = #{semester})
                  AND (#{teacherId} IS NULL OR t.teacher_id = #{teacherId})
            ),
            student_agg AS (
                SELECT studentId,
                       SUM(failFlag) AS failCount,
                       SUM(lowFlag) AS lowCount,
                       SUM(dropFlag) AS dropCount,
                       SUM(riskFlag) AS riskCourseCount,
                       ROUND(AVG(totalScore), 1) AS avgScore,
                       GROUP_CONCAT(
                           CASE WHEN riskFlag = 1
                               THEN CONCAT(courseName, ' ', totalScore, '分')
                           END
                           ORDER BY totalScore
                           SEPARATOR '；'
                       ) AS riskCourses
                FROM course_risk
                GROUP BY studentId
                HAVING SUM(riskFlag) &gt; 0
            ),
            risk_level AS (
                SELECT *,
                       CASE
                           WHEN failCount &gt; 0 OR riskCourseCount &gt;= 3 OR avgScore &lt; 65 THEN 'HIGH'
                           WHEN lowCount &gt;= 2 OR dropCount &gt; 0 OR avgScore &lt; 72 THEN 'MEDIUM'
                           ELSE 'LOW'
                       END AS riskLevel
                FROM student_agg
            )
            """;

    String JOIN_AND_FILTER = """
            FROM risk_level r
            JOIN student s ON r.studentId = s.id
            LEFT JOIN major m ON s.major_id = m.id
            LEFT JOIN clazz cl ON s.class_id = cl.id
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%')
                     OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="majorId != null">
                AND s.major_id = #{majorId}
            </if>
            <if test="classId != null">
                AND s.class_id = #{classId}
            </if>
            <if test="level != null and level != ''">
                AND r.riskLevel = #{level}
            </if>
            """;

    String SELECT_COLUMNS = """
            SELECT r.studentId,
                   s.student_no AS studentNo,
                   s.name AS studentName,
                   m.major_name AS majorName,
                   cl.class_name AS className,
                   r.riskLevel,
                   r.avgScore,
                   r.riskCourseCount,
                   r.failCount,
                   r.lowCount,
                   r.dropCount,
                   r.riskCourses
            """;

    String ORDER_BY = """
            ORDER BY CASE r.riskLevel
                         WHEN 'HIGH' THEN 1
                         WHEN 'MEDIUM' THEN 2
                         ELSE 3
                     END,
                     r.avgScore ASC,
                     s.student_no ASC
            """;

    @Select("<script>" + RISK_CTE + SELECT_COLUMNS + JOIN_AND_FILTER + ORDER_BY +
            "LIMIT #{offset}, #{size}" + "</script>")
    List<Map<String, Object>> page(@Param("offset") int offset,
                                  @Param("size") int size,
                                  @Param("semester") String semester,
                                  @Param("keyword") String keyword,
                                  @Param("majorId") Long majorId,
                                  @Param("classId") Long classId,
                                  @Param("level") String level,
                                  @Param("teacherId") Long teacherId);

    @Select("<script>" + RISK_CTE + "SELECT COUNT(1) " + JOIN_AND_FILTER + "</script>")
    long count(@Param("semester") String semester,
               @Param("keyword") String keyword,
               @Param("majorId") Long majorId,
               @Param("classId") Long classId,
               @Param("level") String level,
               @Param("teacherId") Long teacherId);

    @Select("<script>" + RISK_CTE +
            """
            SELECT COUNT(1) AS total,
                   COALESCE(SUM(CASE WHEN r.riskLevel = 'HIGH' THEN 1 ELSE 0 END), 0) AS highCount,
                   COALESCE(SUM(CASE WHEN r.riskLevel = 'MEDIUM' THEN 1 ELSE 0 END), 0) AS mediumCount,
                   COALESCE(SUM(CASE WHEN r.riskLevel = 'LOW' THEN 1 ELSE 0 END), 0) AS lowCount
            """ +
            JOIN_AND_FILTER + "</script>")
    Map<String, Object> summary(@Param("semester") String semester,
                                @Param("keyword") String keyword,
                                @Param("majorId") Long majorId,
                                @Param("classId") Long classId,
                                @Param("level") String level,
                                @Param("teacherId") Long teacherId);

    @Select("<script>" + RISK_CTE + SELECT_COLUMNS + JOIN_AND_FILTER + ORDER_BY + "</script>")
    List<Map<String, Object>> listForExport(@Param("semester") String semester,
                                            @Param("keyword") String keyword,
                                            @Param("majorId") Long majorId,
                                            @Param("classId") Long classId,
                                            @Param("level") String level,
                                            @Param("teacherId") Long teacherId);
}
