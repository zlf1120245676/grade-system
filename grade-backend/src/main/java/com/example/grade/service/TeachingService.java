package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.common.Constants;
import com.example.grade.entity.Teaching;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.mapper.TeachingMapper;
import com.example.grade.mapper.TeacherMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 开课安排与成绩花名册业务。
 */
@Service
public class TeachingService {

    private final TeachingMapper teachingMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final TeacherMapper teacherMapper;

    public TeachingService(TeachingMapper teachingMapper, EnrollmentMapper enrollmentMapper,
                           TeacherMapper teacherMapper) {
        this.teachingMapper = teachingMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.teacherMapper = teacherMapper;
    }

    public Map<String, Object> adminPage(Integer page, Integer size, String semester, String keyword) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : size;
        Map<String, Object> result = new HashMap<>();
        result.put("records", teachingMapper.adminPage((p - 1) * s, s, semester, keyword));
        result.put("total", teachingMapper.adminCount(semester, keyword));
        return result;
    }

    public List<Map<String, Object>> listForTeacher(Long userId) {
        Long teacherId = currentTeacherId(userId);
        return teachingMapper.listByTeacher(teacherId);
    }

    public Long currentTeacherId(Long userId) {
        var teacher = teacherMapper.findByUserId(userId);
        if (teacher == null) {
            throw new BusinessException("当前账号未关联教师档案");
        }
        return teacher.getId();
    }

    public Map<String, Object> detail(Long id) {
        Map<String, Object> detail = teachingMapper.findViewById(id);
        if (detail == null) {
            throw new BusinessException("开课记录不存在");
        }
        return detail;
    }

    public Map<String, Object> roster(Long teachingId) {
        Map<String, Object> info = detail(teachingId);
        List<Map<String, Object>> students = enrollmentMapper.rosterByTeaching(teachingId);
        Map<String, Object> result = new HashMap<>();
        result.put("teaching", info);
        result.put("students", students);
        return result;
    }

    @Transactional
    public void save(Teaching teaching) {
        validateWeights(teaching);
        if (teaching.getSemester() == null || teaching.getSemester().isBlank()) {
            teaching.setSemester(Constants.CURRENT_SEMESTER);
        }
        if (teaching.getScoreStatus() == null) {
            teaching.setScoreStatus(0);
        }
        if (teaching.getId() == null) {
            teachingMapper.insert(teaching);
        } else {
            teachingMapper.update(teaching);
        }
    }

    @Transactional
    public void delete(Long id) {
        // 一并清理选课记录后删除开课安排
        enrollmentMapper.deleteByTeaching(id);
        teachingMapper.deleteById(id);
    }

    public void validateWeights(Teaching t) {
        int uw = t.getUsualWeight() == null ? 30 : t.getUsualWeight();
        int ew = t.getExamWeight() == null ? 70 : t.getExamWeight();
        if (uw < 0 || ew < 0 || uw + ew != 100) {
            throw new BusinessException("平时成绩与期末成绩占比之和必须为 100%");
        }
        t.setUsualWeight(uw);
        t.setExamWeight(ew);
    }
}
