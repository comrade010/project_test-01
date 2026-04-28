package com.example.scenic.service;

import com.example.scenic.dto.AdminReservationItem;
import com.example.scenic.dto.AdminReservationVisitorItem;
import com.example.scenic.dto.CapacityDto;
import com.example.scenic.dto.DailyPeriodStatsDto;
import com.example.scenic.dto.ReservationCreateRequest;
import com.example.scenic.dto.ReservationReviewRequest;
import com.example.scenic.dto.ReservationVisitorRequest;
import com.example.scenic.dto.TouristReservationItem;
import com.example.scenic.entity.Reservation;
import com.example.scenic.entity.ReservationVisitor;
import com.example.scenic.entity.TimeSlot;
import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.ReservationStatus;
import com.example.scenic.repository.ReservationRepository;
import com.example.scenic.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final ConfigService configService;

    private static final List<ReservationStatus> EFFECTIVE_STATUSES = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.APPROVED
    );

    private static final int MAX_VISITORS_PER_RESERVATION = 5;
    private static final Pattern IDENTITY_CARD_PATTERN = Pattern.compile("^(\\d{17}[\\dXx]|\\d{15})$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Transactional
    public Reservation create(User user, ReservationCreateRequest request) {
        LocalDate today = LocalDate.now();
        if (request.getVisitDate().isBefore(today)) {
            throw new IllegalArgumentException("预约日期不能早于今天");
        }

        TimeSlot slot = timeSlotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new IllegalArgumentException("预约时段不存在"));

        if (!Boolean.TRUE.equals(slot.getEnabled())) {
            throw new IllegalArgumentException("该时段暂不可预约");
        }

        List<ReservationVisitorRequest> visitors = request.getVisitors();
        int ticketCount = request.getTicketCount() == null ? 0 : request.getTicketCount();

        if (ticketCount < 1 || ticketCount > MAX_VISITORS_PER_RESERVATION) {
            throw new IllegalArgumentException("每笔预约人数必须在1到5人之间");
        }
        if (visitors == null || visitors.size() != ticketCount) {
            throw new IllegalArgumentException("预约人数必须与预约对象数量一致");
        }

        validateVisitors(visitors);

        int dailyMax = configService.getDailyMaxVisitors();
        int dayUsed = reservationRepository.sumTicketByDateAndStatus(request.getVisitDate(), EFFECTIVE_STATUSES);
        if (dayUsed + ticketCount > dailyMax) {
            throw new IllegalArgumentException("当日预约人数已达上限");
        }

        int slotUsed = reservationRepository.sumTicketByDateAndSlotAndStatus(request.getVisitDate(), slot.getId(), EFFECTIVE_STATUSES);
        if (slotUsed + ticketCount > slot.getMaxVisitors()) {
            throw new IllegalArgumentException("该时段预约人数已达上限");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setTimeSlot(slot);
        reservation.setVisitDate(request.getVisitDate());
        reservation.setTicketCount(ticketCount);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setUpdatedAt(LocalDateTime.now());

        List<ReservationVisitor> visitorEntities = visitors.stream()
                .map(this::toVisitorEntity)
                .toList();
        visitorEntities.forEach(item -> item.setReservation(reservation));
        reservation.setVisitors(new ArrayList<>(visitorEntities));

        return reservationRepository.save(reservation);
    }

    public List<TouristReservationItem> listMineForTourist(Long userId) {
        return reservationRepository.findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(r -> new TouristReservationItem(
                        r.getId(),
                        r.getVisitDate(),
                        r.getTimeSlot().getSlotName(),
                        r.getTimeSlot().getStartTime(),
                        r.getTimeSlot().getEndTime(),
                        r.getTicketCount(),
                        r.getStatus(),
                        r.getReviewRemark(),
                        r.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void cancel(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("预约记录不存在"));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalStateException("只能取消自己的预约");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELED) {
            throw new IllegalArgumentException("该预约已取消");
        }
        if (reservation.getStatus() == ReservationStatus.REJECTED) {
            throw new IllegalArgumentException("审核驳回的预约无需取消");
        }

        reservation.setStatus(ReservationStatus.CANCELED);
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationRepository.save(reservation);
    }

    @Transactional
    @Scheduled(cron = "0 */5 * * * ?")
    public void autoCancelExpiredReservations() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> expiredPendingReservations = reservationRepository.findByStatusAndVisitDateBefore(
                ReservationStatus.PENDING,
                today
        );
        if (expiredPendingReservations.isEmpty()) {
            return;
        }

        for (Reservation reservation : expiredPendingReservations) {
            reservation.setStatus(ReservationStatus.CANCELED);
            reservation.setReviewRemark("系统自动取消：预约日期已过期");
            reservation.setUpdatedAt(now);
        }
        reservationRepository.saveAll(expiredPendingReservations);
        log.info("Auto canceled {} expired pending reservations at {}", expiredPendingReservations.size(), now);
    }

    public List<AdminReservationItem> listAllForAdmin() {
        return reservationRepository.findByOrderByCreatedAtDesc()
                .stream()
                .map(r -> new AdminReservationItem(
                        r.getId(),
                        r.getUser().getRealName(),
                        r.getUser().getPhone(),
                        r.getVisitDate(),
                        r.getTimeSlot().getSlotName(),
                        r.getTimeSlot().getStartTime(),
                        r.getTimeSlot().getEndTime(),
                        r.getTicketCount(),
                        r.getVisitors().stream()
                                .map(v -> new AdminReservationVisitorItem(
                                        v.getRealName(),
                                        v.getPhone(),
                                        v.getIdentityCard()
                                ))
                                .toList(),
                        r.getStatus(),
                        r.getReviewRemark(),
                        r.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void review(Long reservationId, ReservationReviewRequest request) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("预约记录不存在"));

        if (reservation.getStatus() == ReservationStatus.CANCELED) {
            throw new IllegalArgumentException("预约已取消，无法审核");
        }
        if (reservation.getStatus() == ReservationStatus.APPROVED && request.getApproved()) {
            throw new IllegalArgumentException("该预约已审核通过");
        }

        reservation.setStatus(request.getApproved() ? ReservationStatus.APPROVED : ReservationStatus.REJECTED);
        reservation.setReviewRemark(request.getRemark());
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationRepository.save(reservation);
    }

    public Map<String, Object> statistics() {
        long total = reservationRepository.count();
        long approvedCount = reservationRepository.countByStatus(ReservationStatus.APPROVED);
        long pendingCount = reservationRepository.countByStatus(ReservationStatus.PENDING);
        long rejectedCount = reservationRepository.countByStatus(ReservationStatus.REJECTED);
        long canceledCount = reservationRepository.countByStatus(ReservationStatus.CANCELED);

        int approvedTickets = reservationRepository.sumTicketByStatus(ReservationStatus.APPROVED);
        int pendingTickets = reservationRepository.sumTicketByStatus(ReservationStatus.PENDING);

        return Map.of(
                "totalReservations", total,
                "approvedCount", approvedCount,
                "pendingCount", pendingCount,
                "rejectedCount", rejectedCount,
                "canceledCount", canceledCount,
                "approvedTickets", approvedTickets,
                "pendingTickets", pendingTickets
        );
    }

    public CapacityDto capacityByDate(LocalDate visitDate, List<TimeSlot> enabledSlots) {
        int dailyMax = configService.getDailyMaxVisitors();
        int dailyUsed = reservationRepository.sumTicketByDateAndStatus(visitDate, EFFECTIVE_STATUSES);
        int dailyRemain = Math.max(dailyMax - dailyUsed, 0);

        List<CapacityDto.SlotCapacityItem> slots = enabledSlots.stream()
                .map(slot -> {
                    int used = reservationRepository.sumTicketByDateAndSlotAndStatus(visitDate, slot.getId(), EFFECTIVE_STATUSES);
                    int remain = Math.max(slot.getMaxVisitors() - used, 0);
                    return new CapacityDto.SlotCapacityItem(
                            slot.getId(),
                            slot.getSlotName(),
                            slot.getStartTime(),
                            slot.getEndTime(),
                            slot.getMaxVisitors(),
                            used,
                            remain
                    );
                })
                .toList();

        return new CapacityDto(visitDate, dailyMax, dailyUsed, dailyRemain, slots);
    }

    public List<DailyPeriodStatsDto> dailyPeriodStatistics(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("开始日期和结束日期不能为空");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }

        List<Reservation> approvedReservations =
                reservationRepository.findByVisitDateBetweenAndStatusOrderByVisitDateAscTimeSlot_StartTimeAsc(
                        startDate,
                        endDate,
                        ReservationStatus.APPROVED
                );

        TreeMap<LocalDate, PeriodCounter> counterMap = new TreeMap<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            counterMap.put(date, new PeriodCounter());
        }

        for (Reservation reservation : approvedReservations) {
            LocalDate visitDate = reservation.getVisitDate();
            PeriodCounter counter = counterMap.computeIfAbsent(visitDate, ignored -> new PeriodCounter());
            int tickets = reservation.getTicketCount() == null ? 0 : reservation.getTicketCount();
            LocalTime startTime = reservation.getTimeSlot().getStartTime();

            if (startTime.isBefore(LocalTime.of(12, 0))) {
                counter.morning += tickets;
            } else if (startTime.isBefore(LocalTime.of(18, 0))) {
                counter.noon += tickets;
            } else {
                counter.evening += tickets;
            }
        }

        List<DailyPeriodStatsDto> result = new ArrayList<>();
        for (Map.Entry<LocalDate, PeriodCounter> entry : counterMap.entrySet()) {
            PeriodCounter c = entry.getValue();
            result.add(new DailyPeriodStatsDto(
                    entry.getKey(),
                    c.morning,
                    c.noon,
                    c.evening,
                    c.morning + c.noon + c.evening
            ));
        }

        result.sort(Comparator.comparing(DailyPeriodStatsDto::getVisitDate));
        return result;
    }

    private static class PeriodCounter {
        int morning = 0;
        int noon = 0;
        int evening = 0;
    }

    private ReservationVisitor toVisitorEntity(ReservationVisitorRequest request) {
        ReservationVisitor visitor = new ReservationVisitor();
        visitor.setRealName(request.getRealName().trim());
        visitor.setIdentityCard(request.getIdentityCard().trim().toUpperCase());
        visitor.setPhone(request.getPhone().trim());
        return visitor;
    }

    private void validateVisitors(List<ReservationVisitorRequest> visitors) {
        for (int i = 0; i < visitors.size(); i++) {
            ReservationVisitorRequest item = visitors.get(i);
            String prefix = "第" + (i + 1) + "位预约对象";
            if (item == null) {
                throw new IllegalArgumentException(prefix + "信息不能为空");
            }

            String realName = item.getRealName() == null ? "" : item.getRealName().trim();
            String identityCard = item.getIdentityCard() == null ? "" : item.getIdentityCard().trim();
            String phone = item.getPhone() == null ? "" : item.getPhone().trim();

            if (realName.isEmpty()) {
                throw new IllegalArgumentException(prefix + "姓名不能为空");
            }
            if (!IDENTITY_CARD_PATTERN.matcher(identityCard).matches()) {
                throw new IllegalArgumentException(prefix + "身份证号格式不正确");
            }
            if (!PHONE_PATTERN.matcher(phone).matches()) {
                throw new IllegalArgumentException(prefix + "手机号格式不正确");
            }
        }
    }
}
