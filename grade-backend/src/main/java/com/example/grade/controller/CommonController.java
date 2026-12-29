package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.service.BaseDataService;
import com.example.grade.service.PeopleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录后各角色共用的下拉基础数据。
 */
@RestController
@RequestMapping("/api/common")
public class CommonController {

    private final BaseDataService baseDataService;
    private final PeopleService peopleService;

    public CommonController(BaseDataService baseDataService, PeopleService peopleService) {
        this.baseDataService = baseDataService;
        this.peopleService = peopleService;
    }

    @GetMapping("/majors")
    public Result<?> majors() {
        return Result.ok(baseDataService.listMajors());
    }

    @GetMapping("/classes")
    public Result<?> classes(@RequestParam(required = false) Long majorId) {
        return Result.ok(baseDataService.listClasses(majorId, null));
    }

    @GetMapping("/courses")
    public Result<?> courses() {
        return Result.ok(baseDataService.listAllCourses());
    }

    @GetMapping("/teachers")
    public Result<?> teachers() {
        // 下拉数据使用不分页的精简列表
        return Result.ok(peopleService.pageTeachers(1, 1000, null).get("records"));
    }
}
