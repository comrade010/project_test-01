package com.example.scenic.config;

import com.example.scenic.entity.SystemConfig;
import com.example.scenic.entity.TimeSlot;
import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import com.example.scenic.repository.SystemConfigRepository;
import com.example.scenic.repository.TimeSlotRepository;
import com.example.scenic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initAdmin();
        initTourist();
        initConfig();
        initTimeSlots();
    }

    private void initAdmin() {
        if (userRepository.findByUsername("admin").isPresent()) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setPhone("13900000000");
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);
    }

    private void initTourist() {
        if (userRepository.findByUsername("tourist").isPresent()) {
            return;
        }
        User tourist = new User();
        tourist.setUsername("tourist");
        tourist.setPassword(passwordEncoder.encode("admin123"));
        tourist.setRealName("默认游客");
        tourist.setPhone("13800000000");
        tourist.setRole(UserRole.TOURIST);
        userRepository.save(tourist);
    }

    private void initConfig() {
        if (systemConfigRepository.findByConfigKey("DAILY_MAX_VISITORS").isPresent()) {
            return;
        }
        SystemConfig config = new SystemConfig();
        config.setConfigKey("DAILY_MAX_VISITORS");
        config.setConfigValue("1000");
        config.setDescription("每日最大接待量");
        systemConfigRepository.save(config);
    }

    private void initTimeSlots() {
        if (timeSlotRepository.count() > 0) {
            return;
        }
        saveSlot("上午场", LocalTime.of(8, 0), LocalTime.of(12, 0), 300);
        saveSlot("下午场", LocalTime.of(12, 0), LocalTime.of(16, 0), 400);
        saveSlot("傍晚场", LocalTime.of(16, 0), LocalTime.of(20, 0), 300);
    }

    private void saveSlot(String name, LocalTime start, LocalTime end, int max) {
        TimeSlot slot = new TimeSlot();
        slot.setSlotName(name);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setMaxVisitors(max);
        slot.setEnabled(true);
        timeSlotRepository.save(slot);
    }
}
