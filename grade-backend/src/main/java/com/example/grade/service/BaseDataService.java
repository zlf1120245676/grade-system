package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.entity.Clazz;
import com.example.grade.entity.Course;
import com.example.grade.entity.Major;
import com.example.grade.mapper.ClazzMapper;
import com.example.grade.mapper.CourseMapper;
import com.example.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 专业、班级、课程等基础数据业务。
 */
@Service
public class BaseDataService {

    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;
    private final CourseMapper courseMapper;

    public BaseDataService(MajorMapper majorMapper, ClazzMapper clazzMapper, CourseMapper courseMapper) {
        this.majorMapper = majorMapper;
        this.clazzMapper = clazzMapper;
        this.courseMapper = courseMapper;
    }

    // ---------------- 专业 ----------------
    public List<Major> listMajors() {
        return majorMapper.findAll();
    }

    public void saveMajor(Major major) {
        if (major.getMajorCode() == null || major.getMajorName() == null) {
            throw new BusinessException("专业代码和名称不能为空");
        }
        if (major.getId() == null) {
            majorMapper.insert(major);
        } else {
            majorMapper.update(major);
        }
    }

    public void deleteMajor(Long id) {
        if (majorMapper.countClasses(id) > 0 || majorMapper.countStudents(id) > 0) {
            throw new BusinessException("该专业下存在班级或学生，不能删除");
        }
        majorMapper.deleteById(id);
    }

    // ---------------- 班级 ----------------
    public List<Map<String, Object>> listClasses(Long majorId, String keyword) {
        return clazzMapper.findAllWithMajor(majorId, keyword);
    }

    public void saveClass(Clazz clazz) {
        if (clazz.getClassName() == null || clazz.getMajorId() == null) {
            throw new BusinessException("班级名称和所属专业不能为空");
        }
        if (clazz.getId() == null) {
            clazzMapper.insert(clazz);
        } else {
            clazzMapper.update(clazz);
        }
    }

    public void deleteClass(Long id) {
        if (clazzMapper.countStudents(id) > 0) {
            throw new BusinessException("该班级下仍有学生，不能删除");
        }
        clazzMapper.deleteById(id);
    }

    // ---------------- 课程 ----------------
    public Map<String, Object> pageCourses(Integer page, Integer size, String keyword, String type) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : size;
        List<Map<String, Object>> records = courseMapper.page((p - 1) * s, s, keyword, type);
        long total = courseMapper.count(keyword, type);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        return result;
    }

    public List<Course> listAllCourses() {
        return courseMapper.findAll();
    }

    public void saveCourse(Course course) {
        if (course.getCourseNo() == null || course.getCourseName() == null) {
            throw new BusinessException("课程编号和名称不能为空");
        }
        if (course.getId() == null) {
            courseMapper.insert(course);
        } else {
            courseMapper.update(course);
        }
    }

    public void deleteCourse(Long id) {
        if (courseMapper.countTeachings(id) > 0) {
            throw new BusinessException("该课程已存在开课记录，不能删除");
        }
        courseMapper.deleteById(id);
    }
}
