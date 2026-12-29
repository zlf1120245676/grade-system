package com.example.grade.mapper;

import com.example.grade.entity.Clazz;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClazzMapper {

    @Select("""
            <script>
            SELECT c.id, c.class_name AS className, c.grade, c.major_id AS majorId,
                   m.major_name AS majorName
            FROM clazz c LEFT JOIN major m ON c.major_id = m.id
            <where>
                <if test="majorId != null"> AND c.major_id = #{majorId}</if>
                <if test="keyword != null and keyword != ''">
                    AND c.class_name LIKE CONCAT('%',#{keyword},'%')
                </if>
            </where>
            ORDER BY c.grade DESC, c.id
            </script>
            """)
    List<Map<String, Object>> findAllWithMajor(@Param("majorId") Long majorId,
                                               @Param("keyword") String keyword);

    @Select("SELECT * FROM clazz WHERE id=#{id}")
    Clazz findById(Long id);

    @Insert("INSERT INTO clazz(class_name,grade,major_id) VALUES(#{className},#{grade},#{majorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Clazz clazz);

    @Update("UPDATE clazz SET class_name=#{className},grade=#{grade},major_id=#{majorId} WHERE id=#{id}")
    int update(Clazz clazz);

    @Delete("DELETE FROM clazz WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(1) FROM student WHERE class_id=#{classId}")
    long countStudents(Long classId);
}
