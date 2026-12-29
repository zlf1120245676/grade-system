package com.example.grade.mapper;

import com.example.grade.entity.Teaching;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeachingMapper {

    String SELECT_JOIN = """
            SELECT t.id, t.course_id AS courseId, t.teacher_id AS teacherId,
                   t.class_id AS classId, t.semester, t.classroom,
                   t.schedule_time AS scheduleTime, t.capacity,
                   t.usual_weight AS usualWeight, t.exam_weight AS examWeight,
                   t.score_status AS scoreStatus,
                   c.course_no AS courseNo, c.course_name AS courseName, c.credit,
                   te.name AS teacherName, cl.class_name AS className,
                   (SELECT COUNT(1) FROM enrollment e WHERE e.teaching_id = t.id) AS enrolledCount
            FROM teaching t
            LEFT JOIN course c ON t.course_id = c.id
            LEFT JOIN teacher te ON t.teacher_id = te.id
            LEFT JOIN clazz cl ON t.class_id = cl.id
            """;

    @Select("""
            <script>
            """ + SELECT_JOIN + """
            <where>
                <if test="semester != null and semester != ''"> AND t.semester = #{semester}</if>
                <if test="keyword != null and keyword != ''">
                    AND (c.course_name LIKE CONCAT('%',#{keyword},'%')
                         OR te.name LIKE CONCAT('%',#{keyword},'%')
                         OR cl.class_name LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            ORDER BY t.semester DESC, t.id
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<Map<String, Object>> adminPage(@Param("offset") int offset,
                                        @Param("size") int size,
                                        @Param("semester") String semester,
                                        @Param("keyword") String keyword);

    @Select("""
            <script>
            SELECT COUNT(1) FROM teaching t
            LEFT JOIN course c ON t.course_id = c.id
            LEFT JOIN teacher te ON t.teacher_id = te.id
            LEFT JOIN clazz cl ON t.class_id = cl.id
            <where>
                <if test="semester != null and semester != ''"> AND t.semester = #{semester}</if>
                <if test="keyword != null and keyword != ''">
                    AND (c.course_name LIKE CONCAT('%',#{keyword},'%')
                         OR te.name LIKE CONCAT('%',#{keyword},'%')
                         OR cl.class_name LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            </script>
            """)
    long adminCount(@Param("semester") String semester, @Param("keyword") String keyword);

    @Select(SELECT_JOIN + " WHERE t.teacher_id=#{teacherId} " +
            "ORDER BY t.semester DESC, t.id")
    List<Map<String, Object>> listByTeacher(Long teacherId);

    @Select(SELECT_JOIN + " WHERE t.id=#{id}")
    Map<String, Object> findViewById(Long id);

    @Select("SELECT * FROM teaching WHERE id=#{id}")
    Teaching getById(Long id);

    @Insert("INSERT INTO teaching(course_id,teacher_id,class_id,semester,classroom,schedule_time," +
            "capacity,usual_weight,exam_weight,score_status) VALUES(" +
            "#{courseId},#{teacherId},#{classId},#{semester},#{classroom},#{scheduleTime}," +
            "#{capacity},#{usualWeight},#{examWeight},#{scoreStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teaching teaching);

    @Update("UPDATE teaching SET course_id=#{courseId},teacher_id=#{teacherId},class_id=#{classId}," +
            "semester=#{semester},classroom=#{classroom},schedule_time=#{scheduleTime}," +
            "capacity=#{capacity},usual_weight=#{usualWeight},exam_weight=#{examWeight} WHERE id=#{id}")
    int update(Teaching teaching);

    @Delete("DELETE FROM teaching WHERE id=#{id}")
    int deleteById(Long id);

    @Update("UPDATE teaching SET score_status=#{status} WHERE id=#{id}")
    int updateScoreStatus(@Param("id") Long id, @Param("status") int status);

    /**
     * 学生可选的跨班公选课（class_id 为空），并标记是否已选。
     */
    @Select("""
            SELECT t.id, t.course_id AS courseId, t.teacher_id AS teacherId,
                   t.semester, t.classroom, t.schedule_time AS scheduleTime, t.capacity,
                   c.course_no AS courseNo, c.course_name AS courseName, c.credit, c.hours,
                   te.name AS teacherName,
                   (SELECT COUNT(1) FROM enrollment e WHERE e.teaching_id=t.id) AS enrolledCount,
                   (SELECT COUNT(1) FROM enrollment e WHERE e.teaching_id=t.id AND e.student_id=#{studentId}) AS selected
            FROM teaching t
            LEFT JOIN course c ON t.course_id=c.id
            LEFT JOIN teacher te ON t.teacher_id=te.id
            WHERE t.class_id IS NULL AND t.semester=#{semester}
            ORDER BY t.id
            """)
    List<Map<String, Object>> openElectives(@Param("studentId") Long studentId,
                                            @Param("semester") String semester);
}
