
package com.mediqueue.service;

import com.mediqueue.entity.*;
import com.mediqueue.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class QueueService {

    private final QueueRepository queueRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public QueueService(
            QueueRepository queueRepository,
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository) {
        this.queueRepository = queueRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public QueueEntry generateToken(Long appointmentId) {

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Only booked appointments can enter the queue");
        }

        // First duplicate check
        if (queueRepository.existsByAppointment_Id(appointmentId)) {
            return queueRepository.findByAppointment_Id(appointmentId)
                    .orElseThrow();
        }

        Long doctorId = appointment.getDoctor().getId();

        // Acquire doctor lock
        Doctor doctor = doctorRepository.findByIdForUpdate(doctorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor not found"));

        // Second duplicate check after obtaining the lock
        if (queueRepository.existsByAppointment_Id(appointmentId)) {
            return queueRepository.findByAppointment_Id(appointmentId)
                    .orElseThrow();
        }

        LocalDate date = appointment.getAppointmentDateTime().toLocalDate();

        Integer lastNumber =
                queueRepository.findMaximumQueueNumber(doctorId, date);

        QueueEntry entry = new QueueEntry();
        entry.setAppointment(appointment);
        entry.setDoctor(doctor);
        entry.setQueueDate(date);
        entry.setQueueNumber(lastNumber + 1);
        entry.setStatus(QueueStatus.WAITING);

        return queueRepository.save(entry);
    }

    public List<QueueEntry> getTodayQueue() {
        return queueRepository
                .findByQueueDateOrderByDoctor_FullNameAscQueueNumberAsc(
                        LocalDate.now());
    }

    public List<QueueEntry> getDoctorQueue(Long doctorId) {
        return queueRepository
                .findByDoctor_IdAndQueueDateOrderByQueueNumberAsc(
                        doctorId, LocalDate.now());
    }

    public long getWaitingCount() {
        return queueRepository.countByQueueDateAndStatus(
                LocalDate.now(), QueueStatus.WAITING);
    }

    public long getServingCount() {
        return queueRepository.countByQueueDateAndStatus(
                LocalDate.now(), QueueStatus.IN_PROGRESS);
    }

    public long getCompletedCount() {
        return queueRepository.countByQueueDateAndStatus(
                LocalDate.now(), QueueStatus.COMPLETED);
    }

    @Transactional
    public void callNextPatient(Long doctorId) {

        LocalDate today = LocalDate.now();

        boolean alreadyServing =
                queueRepository.existsByDoctor_IdAndQueueDateAndStatus(
                        doctorId, today, QueueStatus.IN_PROGRESS);

        if (alreadyServing) {
            throw new IllegalStateException(
                    "Complete the currently serving patient first");
        }

        QueueEntry next = queueRepository
                .findFirstByDoctor_IdAndQueueDateAndStatusOrderByQueueNumberAsc(
                        doctorId, today, QueueStatus.WAITING)
                .orElseThrow(() ->
                        new IllegalStateException("No waiting patients"));

        next.setStatus(QueueStatus.IN_PROGRESS);
        next.setCalledAt(LocalDateTime.now());

        queueRepository.save(next);
    }

    @Transactional
    public void completePatient(Long id) {

        QueueEntry entry = getEntry(id);

        if (entry.getStatus() != QueueStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only the currently serving patient can be completed");
        }

        entry.setStatus(QueueStatus.COMPLETED);
        entry.setCompletedAt(LocalDateTime.now());

        queueRepository.save(entry);
    }

    @Transactional
    public void skipPatient(Long id) {

        QueueEntry entry = getEntry(id);

        if (entry.getStatus() != QueueStatus.WAITING
                && entry.getStatus() != QueueStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "This patient cannot be skipped");
        }

        entry.setStatus(QueueStatus.SKIPPED);

        queueRepository.save(entry);
    }

    private QueueEntry getEntry(Long id) {
        return queueRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Queue entry not found"));
    }
}
