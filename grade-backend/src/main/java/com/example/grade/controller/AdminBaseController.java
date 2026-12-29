package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.entity.Clazz;
import com.example.grade.entity.Course;
import com.example.grade.entity.Major;
import com.example.grade.service.BaseDataService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员：专业、班级、课程基础数据维护。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminBaseController {

    private final BaseDataService baseDataService;

    public AdminBaseController(BaseDataService baseDataService) {
        this.baseDataService = baseDataService;
    }

    // ---------------- 专业 ----------------
    @GetMapping("/majors")
    public Result<?> majors() {
        return Result.ok(baseDataService.listMajors());
    }

    @PostMapping("/majors")
    public Result<Void> addMajor(@RequestBody Major major) {
        major.setId(null);
        baseDataService.saveMajor(major);
        return Result.ok();
    }

    @PutMapping("/majors")
    public Result<Void> updateMajor(@RequestBody Major major) {
        baseDataService.saveMajor(major);
        return Result.ok();
    }

    @DeleteMapping("/majors/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        baseDataService.deleteMajor(id);
        return Result.ok();
    }

    // ---------------- 班级 ----------------
    @GetMapping("/classes")
    public Result<?> classes(@RequestParam(required = false) Long majorId,
                             @RequestParam(required = false) String keyword) {
        return Result.ok(baseDataService.listClasses(majorId, keyword));
    }

    @PostMapping("/classes")
    public Result<Void> addClass(@RequestBody Clazz clazz) {
        clazz.setId(null);
        baseDataService.saveClass(clazz);
        return Result.ok();
    }

    @PutMapping("/classes")
    public Result<Void> updateClass(@RequestBody Clazz clazz) {
        baseDataService.saveClass(clazz);
        return Result.ok();
    }

    @DeleteMapping("/classes/{id}")
    public Result<Void> deleteClass(@PathVariable Long id) {
        baseDataService.deleteClass(id);
        return Result.ok();
    }

    // ---------------- 课程 ----------------
    @GetMapping("/courses")
    public Result<?> courses(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String courseType) {
        return Result.ok(baseDataService.pageCourses(page, size, keyword, courseType));
    }

    @PostMapping("/courses")
    public Result<Void> addCourse(@RequestBody Course course) {
        course.setId(null);
        baseDataService.saveCourse(course);
        return Result.ok();
    }

    @PutMapping("/courses")
    public Result<Void> updateCourse(@RequestBody Course course) {
        baseDataService.saveCourse(course);
        return Result.ok();
    }

    @DeleteMapping("/courses/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        baseDataService.deleteCourse(id);
        return Result.ok();
    }
}
