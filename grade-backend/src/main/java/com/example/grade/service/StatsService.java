package com.example.grade.service;

import com.example.grade.common.Constants;
import com.example.grade.mapper.StatsMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员数据看板统计服务。
 */
@Service
public class StatsService {

    private final StatsMapper statsMapper;

    public StatsService(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    public Map<String, Object> overview() {
        Map<String, Object> data = new HashMap<>(statsMapper.overview());
        data.put("semester", Constants.CURRENT_SEMESTER);
        return data;
    }

    public List<Map<String, Object>> majorDistribution() {
        return statsMapper.majorDistribution();
    }

    public Map<String, Object> scoreDistribution(String semester) {
        String term = (semester == null || semester.isBlank()) ? Constants.CURRENT_SEMESTER : semester;
        return statsMapper.scoreDistribution(term);
    }

    public List<Map<String, Object>> classAverage(String semester) {
        String term = (semester == null || semester.isBlank()) ? Constants.CURRENT_SEMESTER : semester;
        return statsMapper.classAverage(term);
    }
}
