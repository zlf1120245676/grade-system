package com.example.grade.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 管理员数据看板统计。
 */
@Mapper
public interface StatsMapper {

    @Select("""
            SELECT
              (SELECT COUNT(1) FROM student) AS studentCount,
              (SELECT COUNT(1) FROM teacher) AS teacherCount,
              (SELECT COUNT(1) FROM course) AS courseCount,
              (SELECT COUNT(1) FROM teaching) AS teachingCount,
              (SELECT COUNT(1) FROM enrollment) AS enrollmentCount
            """)
    Map<String, Object> overview();

    @Select("""
            SELECT m.major_name AS name, COUNT(s.id) AS value
            FROM major m LEFT JOIN student s ON s.major_id = m.id
            GROUP BY m.id, m.major_name ORDER BY m.id
            """)
    List<Map<String, Object>> majorDistribution();

    @Select("""
            SELECT
              SUM(CASE WHEN e.total_score >= 90 THEN 1 ELSE 0 END) AS excellent,
              SUM(CASE WHEN e.total_score >= 80 AND e.total_score < 90 THEN 1 ELSE 0 END) AS good,
              SUM(CASE WHEN e.total_score >= 70 AND e.total_score < 80 THEN 1 ELSE 0 END) AS medium,
              SUM(CASE WHEN e.total_score >= 60 AND e.total_score < 70 THEN 1 ELSE 0 END) AS pass,
              SUM(CASE WHEN e.total_score < 60 THEN 1 ELSE 0 END) AS fail
            FROM enrollment e
            JOIN teaching t ON e.teaching_id = t.id
            WHERE t.score_status = 1 AND e.total_score IS NOT NULL
              AND (#{semester} IS NULL OR t.semester = #{semester})
            """)
    Map<String, Object> scoreDistribution(@Param("semester") String semester);

    @Select("""
            SELECT cl.class_name AS className,
                   ROUND(AVG(e.total_score),1) AS avgScore,
                   COUNT(e.id) AS scoreCount
            FROM enrollment e
            JOIN teaching t ON e.teaching_id = t.id
            JOIN student s ON e.student_id = s.id
            JOIN clazz cl ON s.class_id = cl.id
            WHERE t.score_status = 1 AND e.total_score IS NOT NULL
              AND (#{semester} IS NULL OR t.semester = #{semester})
            GROUP BY cl.id, cl.class_name
            ORDER BY avgScore DESC
            """)
    List<Map<String, Object>> classAverage(@Param("semester") String semester);
}
