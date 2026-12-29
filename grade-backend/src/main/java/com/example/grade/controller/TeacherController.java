package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.dto.ScoreSubmitRequest;
import com.example.grade.mapper.EnrollmentMapper;
import com.example.grade.security.UserContext;
import com.example.grade.service.ScoreService;
import com.example.grade.service.TeachingService;
import com.example.grade.service.WarningService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 教师端：我的授课、成绩录入、成绩分布与课程预警。
 */
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeachingService teachingService;
    private final ScoreService scoreService;
    private final EnrollmentMapper enrollmentMapper;
    private final WarningService warningService;

    public TeacherController(TeachingService teachingService, ScoreService scoreService,
                             EnrollmentMapper enrollmentMapper, WarningService warningService) {
        this.teachingService = teachingService;
        this.scoreService = scoreService;
        this.enrollmentMapper = enrollmentMapper;
        this.warningService = warningService;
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

    @GetMapping("/warnings")
    public Result<?> warnings(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Long classId,
                              @RequestParam(required = false) String level) {
        return Result.ok(warningService.page(
                UserContext.getRole(), UserContext.getUserId(),
                page, size, keyword, null, classId, level));
    }

    @GetMapping("/warnings/summary")
    public Result<?> warningSummary(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long classId) {
        return Result.ok(warningService.summary(
                UserContext.getRole(), UserContext.getUserId(), keyword, null, classId));
    }

    @GetMapping("/warnings/export")
    public ResponseEntity<byte[]> exportWarnings(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Long classId,
                                                  @RequestParam(required = false) String level) {
        byte[] csv = warningService.exportCsv(
                UserContext.getRole(), UserContext.getUserId(), keyword, null, classId, level);
        String fileName = URLEncoder.encode("我的课程预警名单.csv", StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
