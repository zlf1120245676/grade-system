package com.example.grade.mapper;

import com.example.grade.entity.Course;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CourseMapper {

    @Select("""
            <script>
            SELECT c.id, c.course_no AS courseNo, c.course_name AS courseName, c.credit,
                   c.hours, c.course_type AS courseType, c.major_id AS majorId,
                   m.major_name AS majorName
            FROM course c LEFT JOIN major m ON c.major_id = m.id
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (c.course_name LIKE CONCAT('%',#{keyword},'%')
                         OR c.course_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
                <if test="courseType != null and courseType != ''">
                    AND c.course_type = #{courseType}
                </if>
            </where>
            ORDER BY c.id
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<Map<String, Object>> page(@Param("offset") int offset,
                                   @Param("size") int size,
                                   @Param("keyword") String keyword,
                                   @Param("courseType") String courseType);

    @Select("""
            <script>
            SELECT COUNT(1) FROM course c
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (c.course_name LIKE CONCAT('%',#{keyword},'%')
                         OR c.course_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
                <if test="courseType != null and courseType != ''">
                    AND c.course_type = #{courseType}
                </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("courseType") String courseType);

    @Select("SELECT id,course_no AS courseNo,course_name AS courseName,credit,hours," +
            "course_type AS courseType,major_id AS majorId FROM course ORDER BY id")
    List<Course> findAll();

    @Select("SELECT * FROM course WHERE id=#{id}")
    Course findById(Long id);

    @Insert("INSERT INTO course(course_no,course_name,credit,hours,course_type,major_id) " +
            "VALUES(#{courseNo},#{courseName},#{credit},#{hours},#{courseType},#{majorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);

    @Update("UPDATE course SET course_no=#{courseNo},course_name=#{courseName},credit=#{credit}," +
            "hours=#{hours},course_type=#{courseType},major_id=#{majorId} WHERE id=#{id}")
    int update(Course course);

    @Delete("DELETE FROM course WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(1) FROM teaching WHERE course_id=#{courseId}")
    long countTeachings(Long courseId);
}
