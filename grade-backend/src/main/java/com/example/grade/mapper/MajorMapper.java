package com.example.grade.mapper;

import com.example.grade.entity.Major;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MajorMapper {

    @Select("SELECT id,major_code AS majorCode,major_name AS majorName,department,create_time AS createTime " +
            "FROM major ORDER BY id")
    List<Major> findAll();

    @Select("SELECT * FROM major WHERE id=#{id}")
    Major findById(Long id);

    @Insert("INSERT INTO major(major_code,major_name,department) " +
            "VALUES(#{majorCode},#{majorName},#{department})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Major major);

    @Update("UPDATE major SET major_code=#{majorCode},major_name=#{majorName},department=#{department} WHERE id=#{id}")
    int update(Major major);

    @Delete("DELETE FROM major WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(1) FROM clazz WHERE major_id=#{majorId}")
    long countClasses(Long majorId);

    @Select("SELECT COUNT(1) FROM student WHERE major_id=#{majorId}")
    long countStudents(Long majorId);
}
