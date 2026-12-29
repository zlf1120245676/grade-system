package com.example.grade.service;

import com.example.grade.common.BusinessException;
import com.example.grade.common.Constants;
import com.example.grade.mapper.TeacherMapper;
import com.example.grade.mapper.WarningMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 学业风险预警服务：聚合风险学生、生成预警原因和导出 CSV。
 */
@Service
public class WarningService {

    private final WarningMapper warningMapper;
    private final TeacherMapper teacherMapper;

    public WarningService(WarningMapper warningMapper, TeacherMapper teacherMapper) {
        this.warningMapper = warningMapper;
        this.teacherMapper = teacherMapper;
    }

    public Map<String, Object> page(String role, Long userId, Integer page, Integer size,
                                   String keyword, Long majorId, Long classId, String level) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : Math.min(size, 100);
        Long teacherId = resolveTeacherId(role, userId);
        String term = Constants.CURRENT_SEMESTER;

        List<Map<String, Object>> records = warningMapper.page(
                (p - 1) * s, s, term, trim(keyword), majorId, classId, normalizeLevel(level), teacherId);
        decorate(records);

        long total = warningMapper.count(
                term, trim(keyword), majorId, classId, normalizeLevel(level), teacherId);
        return Map.of("records", records, "total", total);
    }

    public Map<String, Object> summary(String role, Long userId,
                                      String keyword, Long majorId, Long classId) {
        Long teacherId = resolveTeacherId(role, userId);
        Map<String, Object> data = warningMapper.summary(
                Constants.CURRENT_SEMESTER, trim(keyword), majorId, classId, null, teacherId);
        if (data != null) {
            data.put("semester", Constants.CURRENT_SEMESTER);
        }
        return data;
    }

    public byte[] exportCsv(String role, Long userId, String keyword,
                            Long majorId, Long classId, String level) {
        Long teacherId = resolveTeacherId(role, userId);
        List<Map<String, Object>> records = warningMapper.listForExport(
                Constants.CURRENT_SEMESTER, trim(keyword), majorId, classId,
                normalizeLevel(level), teacherId);
        decorate(records);

        StringBuilder sb = new StringBuilder();
        sb.append("学号,姓名,专业,班级,风险等级,平均分,风险课程数,不及格门数,低分门数,期末异常门数,预警原因,涉及课程\r\n");
        for (Map<String, Object> row : records) {
            sb.append(csvLine(
                    row.get("studentNo"),
                    row.get("studentName"),
                    row.get("majorName"),
                    row.get("className"),
                    levelName(String.valueOf(row.get("riskLevel"))),
                    row.get("avgScore"),
                    row.get("riskCourseCount"),
                    row.get("failCount"),
                    row.get("lowCount"),
                    row.get("dropCount"),
                    row.get("reasons"),
                    row.get("riskCourses")
            )).append("\r\n");
        }
        // UTF-8 BOM，保证 Excel 直接打开中文不乱码
        byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] result = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(body, 0, result, bom.length, body.length);
        return result;
    }

    private Long resolveTeacherId(String role, Long userId) {
        if (!Constants.ROLE_TEACHER.equals(role)) {
            return null;
        }
        var teacher = teacherMapper.findByUserId(userId);
        if (teacher == null) {
            throw new BusinessException("当前账号未关联教师档案");
        }
        return teacher.getId();
    }

    private void decorate(List<Map<String, Object>> records) {
        for (Map<String, Object> row : records) {
            int fail = asInt(row.get("failCount"));
            int low = asInt(row.get("lowCount"));
            int drop = asInt(row.get("dropCount"));
            int riskCourses = asInt(row.get("riskCourseCount"));

            StringBuilder reason = new StringBuilder();
            if (fail > 0) {
                reason.append(fail).append("门课程不及格");
            }
            if (low > 0) {
                appendSeparator(reason);
                reason.append(low).append(fail > 0 ? "门课程仍处于60-69分低分区间" : "门课程处于60-69分低分区间");
            }
            if (drop > 0) {
                appendSeparator(reason);
                reason.append(drop).append("门课程期末成绩明显低于平时");
            }
            if (riskCourses >= 3) {
                appendSeparator(reason);
                reason.append("多门课程同时存在风险");
            }
            if (reason.isEmpty()) {
                reason.append("存在低分课程，建议持续关注");
            }

            row.put("reasons", reason.toString());
            row.put("riskLevelName", levelName(String.valueOf(row.get("riskLevel"))));
        }
    }

    private void appendSeparator(StringBuilder sb) {
        if (!sb.isEmpty()) {
            sb.append("；");
        }
    }

    private int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return value == null ? 0 : Integer.parseInt(String.valueOf(value));
    }

    private String trim(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeLevel(String level) {
        if (level == null || level.isBlank()) {
            return null;
        }
        String upper = level.trim().toUpperCase();
        return switch (upper) {
            case "HIGH", "MEDIUM", "LOW" -> upper;
            default -> null;
        };
    }

    private String levelName(String level) {
        return switch (level) {
            case "HIGH" -> "高风险";
            case "MEDIUM" -> "中风险";
            case "LOW" -> "低风险";
            default -> "待关注";
        };
    }

    private String csvLine(Object... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line.append(',');
            }
            String text = values[i] == null ? "" : String.valueOf(values[i]);
            line.append('"').append(text.replace("\"", "\"\"")).append('"');
        }
        return line.toString();
    }
}
