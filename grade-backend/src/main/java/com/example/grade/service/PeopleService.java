package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.common.Constants;
import com.example.grade.entity.Student;
import com.example.grade.entity.SysUser;
import com.example.grade.entity.Teacher;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.mapper.StudentMapper;
import com.example.grade.mapper.SysUserMapper;
import com.example.grade.mapper.TeacherMapper;
import com.example.grade.mapper.TeachingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 教师、学生账号与档案的一体化管理。
 * 新增人员时同步创建 sys_user 登录账号，默认密码 123456。
 */
@Service
public class PeopleService {

    private final SysUserMapper userMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final TeachingMapper teachingMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final AuthService authService;

    public PeopleService(SysUserMapper userMapper, TeacherMapper teacherMapper,
                         StudentMapper studentMapper, TeachingMapper teachingMapper,
                         EnrollmentMapper enrollmentMapper, AuthService authService) {
        this.userMapper = userMapper;
        this.teacherMapper = teacherMapper;
        this.studentMapper = studentMapper;
        this.teachingMapper = teachingMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.authService = authService;
    }

    // ---------------- 教师 ----------------
    public Map<String, Object> pageTeachers(Integer page, Integer size, String keyword) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : size;
        Map<String, Object> result = new HashMap<>();
        result.put("records", teacherMapper.page((p - 1) * s, s, keyword));
        result.put("total", teacherMapper.count(keyword));
        return result;
    }

    @Transactional
    public void saveTeacher(Teacher teacher) {
        if (teacher.getTeacherNo() == null || teacher.getName() == null) {
            throw new BusinessException("工号和姓名不能为空");
        }
        if (teacher.getId() == null) {
            if (userMapper.findByUsername(teacher.getTeacherNo()) != null) {
                throw new BusinessException("工号已作为登录账号存在");
            }
            SysUser user = new SysUser();
            user.setUsername(teacher.getTeacherNo());
            user.setPassword(authService.encode(Constants.DEFAULT_PASSWORD));
            user.setRealName(teacher.getName());
            user.setRole(Constants.ROLE_TEACHER);
            user.setStatus(1);
            userMapper.insert(user);
            teacher.setUserId(user.getId());
            teacherMapper.insert(teacher);
        } else {
            Teacher old = teacherMapper.findById(teacher.getId());
            if (old == null) {
                throw new BusinessException("教师不存在");
            }
            teacher.setUserId(old.getUserId());
            teacherMapper.update(teacher);
            userMapper.updateRealName(old.getUserId(), teacher.getName());
        }
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = teacherMapper.findById(id);
        if (teacher == null) {
            return;
        }
        if (!teachingMapper.listByTeacher(id).isEmpty()) {
            throw new BusinessException("该教师存在授课安排，请先删除其开课记录");
        }
        teacherMapper.deleteById(id);
        userMapper.deleteById(teacher.getUserId());
    }

    // ---------------- 学生 ----------------
    public Map<String, Object> pageStudents(Integer page, Integer size, String keyword,
                                           Long majorId, Long classId) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : size;
        Map<String, Object> result = new HashMap<>();
        result.put("records", studentMapper.page((p - 1) * s, s, keyword, majorId, classId));
        result.put("total", studentMapper.count(keyword, majorId, classId));
        return result;
    }

    @Transactional
    public void saveStudent(Student student) {
        if (student.getStudentNo() == null || student.getName() == null
                || student.getMajorId() == null || student.getClassId() == null) {
            throw new BusinessException("学号、姓名、专业和班级不能为空");
        }
        if (student.getId() == null) {
            if (userMapper.findByUsername(student.getStudentNo()) != null) {
                throw new BusinessException("学号已作为登录账号存在");
            }
            SysUser user = new SysUser();
            user.setUsername(student.getStudentNo());
            user.setPassword(authService.encode(Constants.DEFAULT_PASSWORD));
            user.setRealName(student.getName());
            user.setRole(Constants.ROLE_STUDENT);
            user.setStatus(1);
            userMapper.insert(user);
            student.setUserId(user.getId());
            studentMapper.insert(student);
        } else {
            Student old = studentMapper.findById(student.getId());
            if (old == null) {
                throw new BusinessException("学生不存在");
            }
            student.setUserId(old.getUserId());
            studentMapper.update(student);
            userMapper.updateRealName(old.getUserId(), student.getName());
        }
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            return;
        }
        if (!enrollmentMapper.scoresByStudent(id).isEmpty()) {
            throw new BusinessException("该学生存在选课或成绩记录，不能直接删除");
        }
        studentMapper.deleteById(id);
        userMapper.deleteById(student.getUserId());
    }

    public void resetPassword(Long userId) {
        userMapper.updatePassword(userId, authService.encode(Constants.DEFAULT_PASSWORD));
    }
}
