
package com.mediqueue.controller;

import com.mediqueue.entity.MedicalRecord;
import com.mediqueue.repository.PatientRepository;
import com.mediqueue.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final PatientRepository patientRepository;

    public MedicalRecordController(
            MedicalRecordService medicalRecordService,
            PatientRepository patientRepository) {
        this.medicalRecordService = medicalRecordService;
        this.patientRepository = patientRepository;
    }

    @GetMapping
    public String listRecords(Model model) {
        model.addAttribute("records", medicalRecordService.getAllRecords());
        return "medical-records";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("medicalRecord", new MedicalRecord());
        model.addAttribute("patients", patientRepository.findAll());
        return "add-medical-record";
    }

    @PostMapping("/save")
    public String saveRecord(
            @Valid @ModelAttribute("medicalRecord") MedicalRecord record,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("patients", patientRepository.findAll());
            return "add-medical-record";
        }

        if (record.getPatient() == null ||
                record.getPatient().getId() == null ||
                !patientRepository.existsById(record.getPatient().getId())) {
            result.rejectValue("patient", "invalid.patient", "Please select a valid patient");
            model.addAttribute("patients", patientRepository.findAll());
            return "add-medical-record";
        }

        record.setPatient(patientRepository.findById(record.getPatient().getId())
                .orElseThrow(() -> new RuntimeException("Patient not found")));

        medicalRecordService.saveRecord(record);
        return "redirect:/medical-records";
    }

    @GetMapping("/history/{patientId}")
    public String patientHistory(@PathVariable Long patientId, Model model) {
        model.addAttribute("records",
                medicalRecordService.getPatientHistory(patientId));
        model.addAttribute("patient",
                patientRepository.findById(patientId)
                        .orElseThrow(() -> new RuntimeException("Patient not found")));
        return "patient-medical-history";
    }
}
