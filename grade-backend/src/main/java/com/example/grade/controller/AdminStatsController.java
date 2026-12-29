package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员数据看板。
 */
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final StatsService statsService;

    public AdminStatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<?> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/major-distribution")
    public Result<?> majorDistribution() {
        return Result.ok(statsService.majorDistribution());
    }

    @GetMapping("/score-distribution")
    public Result<?> scoreDistribution(@RequestParam(required = false) String semester) {
        return Result.ok(statsService.scoreDistribution(semester));
    }

    @GetMapping("/class-average")
    public Result<?> classAverage(@RequestParam(required = false) String semester) {
        return Result.ok(statsService.classAverage(semester));
    }
}
