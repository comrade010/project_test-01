package com.example.scenic.repository;

import com.example.scenic.entity.Reservation;
import com.example.scenic.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTimeSlot_Id(Long slotId);

    @EntityGraph(attributePaths = {"timeSlot"})
    List<Reservation> findByUser_IdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "timeSlot"})
    List<Reservation> findByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(r.ticketCount),0) from Reservation r where r.visitDate = :visitDate and r.status in :statuses")
    Integer sumTicketByDateAndStatus(@Param("visitDate") LocalDate visitDate,
                                     @Param("statuses") List<ReservationStatus> statuses);

    @Query("select coalesce(sum(r.ticketCount),0) from Reservation r where r.visitDate = :visitDate and r.timeSlot.id = :slotId and r.status in :statuses")
    Integer sumTicketByDateAndSlotAndStatus(@Param("visitDate") LocalDate visitDate,
                                            @Param("slotId") Long slotId,
                                            @Param("statuses") List<ReservationStatus> statuses);

    @Query("select count(r) from Reservation r where r.status = :status")
    Long countByStatus(@Param("status") ReservationStatus status);

    @Query("select coalesce(sum(r.ticketCount),0) from Reservation r where r.status = :status")
    Integer sumTicketByStatus(@Param("status") ReservationStatus status);

    @EntityGraph(attributePaths = {"timeSlot"})
    List<Reservation> findByVisitDateBetweenAndStatusOrderByVisitDateAscTimeSlot_StartTimeAsc(
            LocalDate startDate,
            LocalDate endDate,
            ReservationStatus status
    );

    List<Reservation> findByStatusAndVisitDateBefore(ReservationStatus status, LocalDate visitDate);
}
