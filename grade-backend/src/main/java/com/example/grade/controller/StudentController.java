package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.security.UserContext;
import com.example.grade.service.StudentService;
import org.springframework.web.bind.annotation.*;

/**
 * 学生端：个人信息、公选课选课/退课、成绩与绩点。
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/profile")
    public Result<?> profile() {
        return Result.ok(studentService.profile(UserContext.getUserId()));
    }

    @GetMapping("/electives")
    public Result<?> electives() {
        return Result.ok(studentService.availableElectives(UserContext.getUserId()));
    }

    @PostMapping("/select/{teachingId}")
    public Result<Void> select(@PathVariable Long teachingId) {
        studentService.selectCourse(UserContext.getUserId(), teachingId);
        return Result.ok();
    }

    @DeleteMapping("/drop/{teachingId}")
    public Result<Void> drop(@PathVariable Long teachingId) {
        studentService.dropCourse(UserContext.getUserId(), teachingId);
        return Result.ok();
    }

    @GetMapping("/scores")
    public Result<?> scores() {
        return Result.ok(studentService.myScores(UserContext.getUserId()));
    }
}
