package com.example.scenic.repository;

import com.example.scenic.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByEnabledTrueOrderByStartTimeAsc();
}
