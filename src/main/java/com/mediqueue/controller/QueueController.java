package com.mediqueue.controller;

import com.mediqueue.entity.QueueStatus;
import com.mediqueue.service.DoctorService;
import com.mediqueue.service.QueueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/queue")
public class QueueController {

    private final QueueService queueService;
    private final DoctorService doctorService;

    public QueueController(
            QueueService queueService,
            DoctorService doctorService) {
        this.queueService = queueService;
        this.doctorService = doctorService;
    }

    @GetMapping
    public String queueDashboard(Model model) {

        model.addAttribute("queueEntries", queueService.getTodayQueue());
        model.addAttribute("doctors", doctorService.getAllDoctors());

        model.addAttribute("waitingCount", queueService.getWaitingCount());
        model.addAttribute("servingCount", queueService.getServingCount());
        model.addAttribute("completedCount", queueService.getCompletedCount());

        return "queue";
    }

    @PostMapping("/call-next/{doctorId}")
    public String callNext(
            @PathVariable Long doctorId,
            RedirectAttributes redirectAttributes) {

        try {
            queueService.callNextPatient(doctorId);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Next patient called successfully!");

        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/queue";
    }

    @PostMapping("/complete/{id}")
    public String complete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            queueService.completePatient(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Patient marked as completed!");

        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/queue";
    }

    @PostMapping("/skip/{id}")
    public String skip(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            queueService.skipPatient(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Patient skipped successfully!");

        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/queue";
    }
}