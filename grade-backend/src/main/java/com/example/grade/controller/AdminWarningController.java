package com.example.grade.controller;

import com.example.grade.common.Result;
import com.example.grade.security.UserContext;
import com.example.grade.service.WarningService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 管理员：全校学业风险预警。
 */
@RestController
@RequestMapping("/api/admin/warnings")
public class AdminWarningController {

    private final WarningService warningService;

    public AdminWarningController(WarningService warningService) {
        this.warningService = warningService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long majorId,
                          @RequestParam(required = false) Long classId,
                          @RequestParam(required = false) String level) {
        return Result.ok(warningService.page(
                UserContext.getRole(), UserContext.getUserId(),
                page, size, keyword, majorId, classId, level));
    }

    @GetMapping("/summary")
    public Result<?> summary(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Long majorId,
                             @RequestParam(required = false) Long classId) {
        return Result.ok(warningService.summary(
                UserContext.getRole(), UserContext.getUserId(), keyword, majorId, classId));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long majorId,
                                         @RequestParam(required = false) Long classId,
                                         @RequestParam(required = false) String level) {
        byte[] csv = warningService.exportCsv(
                UserContext.getRole(), UserContext.getUserId(), keyword, majorId, classId, level);
        String fileName = URLEncoder.encode("学业风险预警名单.csv", StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
