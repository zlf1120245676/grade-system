package com.example.grade.mapper;

import com.example.grade.entity.Teacher;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeacherMapper {

    @Select("""
            <script>
            SELECT t.id, t.user_id AS userId, t.teacher_no AS teacherNo, t.name,
                   t.gender, t.title, t.department, t.phone, u.username, u.status
            FROM teacher t LEFT JOIN sys_user u ON t.user_id = u.id
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (t.name LIKE CONCAT('%',#{keyword},'%')
                         OR t.teacher_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            ORDER BY t.id
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<Map<String, Object>> page(@Param("offset") int offset,
                                   @Param("size") int size,
                                   @Param("keyword") String keyword);

    @Select("""
            <script>
            SELECT COUNT(1) FROM teacher t
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (t.name LIKE CONCAT('%',#{keyword},'%')
                         OR t.teacher_no LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword);

    @Select("SELECT * FROM teacher WHERE user_id=#{userId}")
    Teacher findByUserId(Long userId);

    @Select("SELECT * FROM teacher WHERE id=#{id}")
    Teacher findById(Long id);

    @Select("SELECT t.id,t.name,t.teacher_no AS teacherNo FROM teacher t ORDER BY t.id")
    List<Map<String, Object>> findAll();

    @Insert("INSERT INTO teacher(user_id,teacher_no,name,gender,title,department,phone) " +
            "VALUES(#{userId},#{teacherNo},#{name},#{gender},#{title},#{department},#{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher teacher);

    @Update("UPDATE teacher SET teacher_no=#{teacherNo},name=#{name},gender=#{gender}," +
            "title=#{title},department=#{department},phone=#{phone} WHERE id=#{id}")
    int update(Teacher teacher);

    @Delete("DELETE FROM teacher WHERE id=#{id}")
    int deleteById(Long id);
}
