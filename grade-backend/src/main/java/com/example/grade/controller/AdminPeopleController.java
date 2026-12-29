package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.entity.Student;
import com.example.grade.entity.Teacher;
import com.example.grade.service.PeopleService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员：教师、学生账号与档案管理。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminPeopleController {

    private final PeopleService peopleService;

    public AdminPeopleController(PeopleService peopleService) {
        this.peopleService = peopleService;
    }

    // ---------------- 教师 ----------------
    @GetMapping("/teachers")
    public Result<?> teachers(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) String keyword) {
        return Result.ok(peopleService.pageTeachers(page, size, keyword));
    }

    @PostMapping("/teachers")
    public Result<Void> addTeacher(@RequestBody Teacher teacher) {
        teacher.setId(null);
        peopleService.saveTeacher(teacher);
        return Result.ok();
    }

    @PutMapping("/teachers")
    public Result<Void> updateTeacher(@RequestBody Teacher teacher) {
        peopleService.saveTeacher(teacher);
        return Result.ok();
    }

    @DeleteMapping("/teachers/{id}")
    public Result<Void> deleteTeacher(@PathVariable Long id) {
        peopleService.deleteTeacher(id);
        return Result.ok();
    }

    // ---------------- 学生 ----------------
    @GetMapping("/students")
    public Result<?> students(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Long majorId,
                              @RequestParam(required = false) Long classId) {
        return Result.ok(peopleService.pageStudents(page, size, keyword, majorId, classId));
    }

    @PostMapping("/students")
    public Result<Void> addStudent(@RequestBody Student student) {
        student.setId(null);
        peopleService.saveStudent(student);
        return Result.ok();
    }

    @PutMapping("/students")
    public Result<Void> updateStudent(@RequestBody Student student) {
        peopleService.saveStudent(student);
        return Result.ok();
    }

    @DeleteMapping("/students/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        peopleService.deleteStudent(id);
        return Result.ok();
    }

    @PutMapping("/users/{userId}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long userId) {
        peopleService.resetPassword(userId);
        return Result.ok();
    }
}
