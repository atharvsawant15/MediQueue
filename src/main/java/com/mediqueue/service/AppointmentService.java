package com.mediqueue.service;

import com.mediqueue.entity.*;
import com.mediqueue.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final QueueService queueService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            QueueService queueService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.queueService = queueService;
    }

    @Transactional
    public Appointment bookAppointment(
            Appointment appointment,
            Long patientId,
            Long doctorId) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor not found"));

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentNumber(generateAppointmentNumber());
        appointment.setStatus(AppointmentStatus.BOOKED);

        Appointment saved =
                appointmentRepository.save(appointment);

        // Automatically generate the queue token
        queueService.generateToken(saved.getId());

        return saved;
    }

    private String generateAppointmentNumber() {

        String appointmentNumber;

        do {
            long number = System.currentTimeMillis() % 90000 + 10000;
            appointmentNumber = "MQA" + number;

        } while (appointmentRepository
                .existsByAppointmentNumber(appointmentNumber));

        return appointmentNumber;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository
                .findAllByOrderByAppointmentDateTimeDesc();
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found"));
    }

    @Transactional
    public void updateAppointmentStatus(
            Long id, AppointmentStatus status) {

        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
    }

    public long getAppointmentCount() {
        return appointmentRepository.count();
    }

    public long getAppointmentCountByStatus(
            AppointmentStatus status) {
        return appointmentRepository.countByStatus(status);
    }
}