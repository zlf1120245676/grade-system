package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.dto.ScoreSubmitRequest;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.security.UserContext;
import com.example.grade.service.ScoreService;
import com.example.grade.service.TeachingService;
import org.springframework.web.bind.annotation.*;

/**
 * 教师端：我的授课、成绩录入与分布统计。
 */
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeachingService teachingService;
    private final ScoreService scoreService;
    private final EnrollmentMapper enrollmentMapper;

    public TeacherController(TeachingService teachingService, ScoreService scoreService,
                             EnrollmentMapper enrollmentMapper) {
        this.teachingService = teachingService;
        this.scoreService = scoreService;
        this.enrollmentMapper = enrollmentMapper;
    }

    @GetMapping("/teachings")
    public Result<?> myTeachings() {
        return Result.ok(teachingService.listForTeacher(UserContext.getUserId()));
    }

    @GetMapping("/teachings/{id}/roster")
    public Result<?> roster(@PathVariable Long id) {
        return Result.ok(teachingService.roster(id));
    }

    @PostMapping("/teachings/{id}/scores")
    public Result<Void> saveScores(@PathVariable Long id, @RequestBody ScoreSubmitRequest request) {
        scoreService.saveScores(UserContext.getUserId(), id, request);
        return Result.ok();
    }

    @GetMapping("/teachings/{id}/distribution")
    public Result<?> distribution(@PathVariable Long id) {
        return Result.ok(enrollmentMapper.distributionByTeaching(id));
    }
}
