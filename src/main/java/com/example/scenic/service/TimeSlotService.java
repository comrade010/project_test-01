package com.example.scenic.service;

import com.example.scenic.dto.TimeSlotRequest;
import com.example.scenic.entity.TimeSlot;
import com.example.scenic.repository.ReservationRepository;
import com.example.scenic.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final ReservationRepository reservationRepository;

    public List<TimeSlot> listAll() {
        return timeSlotRepository.findAll().stream()
                .sorted(Comparator.comparing(TimeSlot::getStartTime))
                .toList();
    }

    public List<TimeSlot> listEnabled() {
        return timeSlotRepository.findByEnabledTrueOrderByStartTimeAsc();
    }

    public TimeSlot create(TimeSlotRequest request) {
        validateTime(request);
        TimeSlot timeSlot = new TimeSlot();
        apply(timeSlot, request);
        return timeSlotRepository.save(timeSlot);
    }

    public TimeSlot update(Long id, TimeSlotRequest request) {
        validateTime(request);
        TimeSlot timeSlot = timeSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("时段不存在"));
        apply(timeSlot, request);
        return timeSlotRepository.save(timeSlot);
    }

    public void delete(Long id) {
        if (!timeSlotRepository.existsById(id)) {
            throw new IllegalArgumentException("时段不存在");
        }
        if (reservationRepository.existsByTimeSlot_Id(id)) {
            throw new IllegalArgumentException("该时段已有预约记录，无法删除。请先停用该时段，或取消/处理相关预约后再删除。");
        }
        timeSlotRepository.deleteById(id);
    }

    private void validateTime(TimeSlotRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
    }

    private void apply(TimeSlot slot, TimeSlotRequest request) {
        slot.setSlotName(request.getSlotName());
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setMaxVisitors(request.getMaxVisitors());
        slot.setEnabled(request.getEnabled() == null || request.getEnabled());
    }
}
