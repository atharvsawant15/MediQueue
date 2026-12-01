package com.mediqueue.repository;

import org.springframework.data.jpa.repository.Query;

import com.mediqueue.entity.QueueEntry;
import com.mediqueue.entity.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QueueRepository
        extends JpaRepository<QueueEntry, Long> {

    boolean existsByAppointment_Id(Long appointmentId);

    Optional<QueueEntry> findByAppointment_Id(Long appointmentId);

    List<QueueEntry> findByQueueDateOrderByDoctor_FullNameAscQueueNumberAsc(
            LocalDate date);

    List<QueueEntry> findByDoctor_IdAndQueueDateOrderByQueueNumberAsc(
            Long doctorId, LocalDate date);

    Optional<QueueEntry>
    findFirstByDoctor_IdAndQueueDateAndStatusOrderByQueueNumberAsc(
            Long doctorId,
            LocalDate date,
            QueueStatus status
    );

    long countByQueueDateAndStatus(
            LocalDate date, QueueStatus status);

    long countByDoctor_IdAndQueueDateAndStatus(
            Long doctorId, LocalDate date, QueueStatus status);

    boolean existsByDoctor_IdAndQueueDateAndStatus(
            Long doctorId, LocalDate date, QueueStatus status);

    @Query("SELECT COALESCE(MAX(q.queueNumber), 0) " +
            "FROM QueueEntry q " +
            "WHERE q.doctor.id = :doctorId " +
            "AND q.queueDate = :date")
    Integer findMaximumQueueNumber(
            @org.springframework.data.repository.query.Param("doctorId")
            Long doctorId,
            @org.springframework.data.repository.query.Param("date")
            LocalDate date
    );
}