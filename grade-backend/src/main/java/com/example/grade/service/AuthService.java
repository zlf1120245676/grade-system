package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.common.Constants;
import com.example.grade.entity.Student;
import com.example.grade.entity.SysUser;
import com.example.grade.entity.Teacher;
import com.example.grade.mapper.StudentMapper;
import com.example.grade.mapper.SysUserMapper;
import com.example.grade.mapper.TeacherMapper;
import com.example.grade.security.JwtUtil;
import com.example.grade.security.LoginUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录认证与当前用户信息。
 */
@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(SysUserMapper userMapper, TeacherMapper teacherMapper,
                       StudentMapper studentMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.teacherMapper = teacherMapper;
        this.studentMapper = studentMapper;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String username, String password) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        return result;
    }

    public Map<String, Object> info(LoginUser loginUser) {
        SysUser user = userMapper.findById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());

        if (Constants.ROLE_TEACHER.equals(user.getRole())) {
            Teacher teacher = teacherMapper.findByUserId(user.getId());
            if (teacher != null) {
                result.put("teacherId", teacher.getId());
                result.put("teacherNo", teacher.getTeacherNo());
                result.put("title", teacher.getTitle());
                result.put("department", teacher.getDepartment());
            }
        } else if (Constants.ROLE_STUDENT.equals(user.getRole())) {
            Student student = studentMapper.findByUserId(user.getId());
            if (student != null) {
                result.put("studentId", student.getId());
                result.put("studentNo", student.getStudentNo());
                result.put("majorId", student.getMajorId());
                result.put("classId", student.getClassId());
                result.put("enrollmentYear", student.getEnrollmentYear());
            }
        }
        return result;
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.findById(userId);
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能少于6位");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
    }

    public String encode(String raw) {
        return passwordEncoder.encode(raw);
    }
}
