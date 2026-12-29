package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.entity.Teaching;
import com.example.grade.service.TeachingService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员：开课安排管理与成绩花名册查看。
 */
@RestController
@RequestMapping("/api/admin/teachings")
public class AdminTeachingController {

    private final TeachingService teachingService;

    public AdminTeachingController(TeachingService teachingService) {
        this.teachingService = teachingService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String semester,
                          @RequestParam(required = false) String keyword) {
        return Result.ok(teachingService.adminPage(page, size, semester, keyword));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(teachingService.detail(id));
    }

    @GetMapping("/{id}/roster")
    public Result<?> roster(@PathVariable Long id) {
        return Result.ok(teachingService.roster(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Teaching teaching) {
        teaching.setId(null);
        teaching.setScoreStatus(0);
        teachingService.save(teaching);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Teaching teaching) {
        teachingService.save(teaching);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        teachingService.delete(id);
        return Result.ok();
    }
}
