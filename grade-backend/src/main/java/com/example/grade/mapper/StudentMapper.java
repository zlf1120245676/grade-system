package com.example.grade.mapper;

import com.example.grade.entity.Student;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {

    @Select("""
            <script>
            SELECT s.id, s.user_id AS userId, s.student_no AS studentNo, s.name, s.gender,
                   s.major_id AS majorId, s.class_id AS classId,
                   s.enrollment_year AS enrollmentYear, s.phone,
                   m.major_name AS majorName, c.class_name AS className, u.username, u.status
            FROM student s
            LEFT JOIN major m ON s.major_id = m.id
            LEFT JOIN clazz c ON s.class_id = c.id
            LEFT JOIN sys_user u ON s.user_id = u.id
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (s.name LIKE CONCAT('%',#{keyword},'%')
                         OR s.student_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
                <if test="majorId != null"> AND s.major_id = #{majorId}</if>
                <if test="classId != null"> AND s.class_id = #{classId}</if>
            </where>
            ORDER BY s.student_no
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<Map<String, Object>> page(@Param("offset") int offset,
                                   @Param("size") int size,
                                   @Param("keyword") String keyword,
                                   @Param("majorId") Long majorId,
                                   @Param("classId") Long classId);

    @Select("""
            <script>
            SELECT COUNT(1) FROM student s
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (s.name LIKE CONCAT('%',#{keyword},'%')
                         OR s.student_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
                <if test="majorId != null"> AND s.major_id = #{majorId}</if>
                <if test="classId != null"> AND s.class_id = #{classId}</if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword,
               @Param("majorId") Long majorId,
               @Param("classId") Long classId);

    @Select("SELECT * FROM student WHERE user_id=#{userId}")
    Student findByUserId(Long userId);

    @Select("SELECT * FROM student WHERE id=#{id}")
    Student findById(Long id);

    @Insert("INSERT INTO student(user_id,student_no,name,gender,major_id,class_id,enrollment_year,phone) " +
            "VALUES(#{userId},#{studentNo},#{name},#{gender},#{majorId},#{classId},#{enrollmentYear},#{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Student student);

    @Update("UPDATE student SET student_no=#{studentNo},name=#{name},gender=#{gender}," +
            "major_id=#{majorId},class_id=#{classId},enrollment_year=#{enrollmentYear},phone=#{phone} " +
            "WHERE id=#{id}")
    int update(Student student);

    @Delete("DELETE FROM student WHERE id=#{id}")
    int deleteById(Long id);
}
