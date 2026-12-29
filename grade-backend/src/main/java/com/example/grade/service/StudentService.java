package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.common.Constants;
import com.example.grade.entity.Enrollment;
import com.example.grade.entity.Student;
import com.example.grade.entity.Teaching;
import com.example.grade.mapper.ClazzMapper;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.mapper.MajorMapper;
import com.example.grade.mapper.StudentMapper;
import com.example.grade.mapper.TeachingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端：个人信息、公选课选课/退课、成绩与绩点查询。
 */
@Service
public class StudentService {

    private final StudentMapper studentMapper;
    private final TeachingMapper teachingMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;

    public StudentService(StudentMapper studentMapper, TeachingMapper teachingMapper,
                          EnrollmentMapper enrollmentMapper, MajorMapper majorMapper,
                          ClazzMapper clazzMapper) {
        this.studentMapper = studentMapper;
        this.teachingMapper = teachingMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.majorMapper = majorMapper;
        this.clazzMapper = clazzMapper;
    }

    public Long currentStudentId(Long userId) {
        Student student = studentMapper.findByUserId(userId);
        if (student == null) {
            throw new BusinessException("当前账号未关联学生档案");
        }
        return student.getId();
    }

    public Map<String, Object> profile(Long userId) {
        Student student = studentMapper.findByUserId(userId);
        if (student == null) {
            throw new BusinessException("学生档案不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", student.getId());
        result.put("studentNo", student.getStudentNo());
        result.put("name", student.getName());
        result.put("gender", student.getGender());
        result.put("enrollmentYear", student.getEnrollmentYear());
        result.put("phone", student.getPhone());
        result.put("majorName", majorMapper.findById(student.getMajorId()) != null
                ? majorMapper.findById(student.getMajorId()).getMajorName() : "");
        result.put("className", clazzMapper.findById(student.getClassId()) != null
                ? clazzMapper.findById(student.getClassId()).getClassName() : "");
        return result;
    }

    public List<Map<String, Object>> availableElectives(Long userId) {
        Long studentId = currentStudentId(userId);
        return teachingMapper.openElectives(studentId, Constants.CURRENT_SEMESTER);
    }

    @Transactional
    public void selectCourse(Long userId, Long teachingId) {
        Long studentId = currentStudentId(userId);
        Map<String, Object> teaching = teachingMapper.findViewById(teachingId);
        if (teaching == null) {
            throw new BusinessException("开课班不存在");
        }
        if (teaching.get("classId") != null) {
            throw new BusinessException("该课程为班级统一排课，无需自主选课");
        }
        Object scoreStatus = teaching.get("scoreStatus");
        if (scoreStatus != null && ((Number) scoreStatus).intValue() == 1) {
            throw new BusinessException("该课程成绩已提交，选课已截止");
        }
        if (enrollmentMapper.findByTeachingAndStudent(teachingId, studentId) != null) {
            throw new BusinessException("你已经选择了这门课程");
        }
        long enrolled = enrollmentMapper.countByTeaching(teachingId);
        int capacity = ((Number) teaching.get("capacity")).intValue();
        if (enrolled >= capacity) {
            throw new BusinessException("该课程选课人数已满");
        }
        enrollmentMapper.insert(teachingId, studentId);
    }

    @Transactional
    public void dropCourse(Long userId, Long teachingId) {
        Long studentId = currentStudentId(userId);
        Enrollment enrollment = enrollmentMapper.findByTeachingAndStudent(teachingId, studentId);
        if (enrollment == null) {
            throw new BusinessException("未找到该选课记录");
        }
        Teaching teaching = teachingMapper.getById(teachingId);
        if (teaching != null && teaching.getScoreStatus() == 1) {
            throw new BusinessException("成绩已提交，不能退课");
        }
        enrollmentMapper.deleteById(enrollment.getId());
    }

    public Map<String, Object> myScores(Long userId) {
        Long studentId = currentStudentId(userId);
        List<Map<String, Object>> scores = enrollmentMapper.scoresByStudent(studentId);
        Map<String, Object> summary = enrollmentMapper.summaryByStudent(studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("records", scores);
        result.put("summary", summary);
        return result;
    }
}
