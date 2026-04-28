package com.example.scenic.service;

import com.example.scenic.entity.SystemConfig;
import com.example.scenic.repository.SystemConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfigService {

    private static final String DAILY_MAX_KEY = "DAILY_MAX_VISITORS";

    private final SystemConfigRepository systemConfigRepository;

    public int getDailyMaxVisitors() {
        return Integer.parseInt(systemConfigRepository.findByConfigKey(DAILY_MAX_KEY)
                .orElseThrow(() -> new IllegalStateException("系统未初始化每日接待量配置"))
                .getConfigValue());
    }

    @Transactional
    public void setDailyMaxVisitors(int count) {
        SystemConfig config = systemConfigRepository.findByConfigKey(DAILY_MAX_KEY)
                .orElseGet(() -> {
                    SystemConfig c = new SystemConfig();
                    c.setConfigKey(DAILY_MAX_KEY);
                    c.setDescription("每日最大接待量");
                    return c;
                });
        config.setConfigValue(String.valueOf(count));
        systemConfigRepository.save(config);
    }

    public Map<String, Object> getFlowConfig() {
        Map<String, Object> map = new HashMap<>();
        map.put("dailyMaxVisitors", getDailyMaxVisitors());
        return map;
    }
}
