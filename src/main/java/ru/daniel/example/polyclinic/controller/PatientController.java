package ru.daniel.example.polyclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.daniel.example.polyclinic.model.Patient;
import ru.daniel.example.polyclinic.service.DoctorService;
import ru.daniel.example.polyclinic.service.PatientService;
import ru.daniel.example.polyclinic.service.RoomService;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final RoomService roomService;

    public PatientController(PatientService patientService,
                             DoctorService doctorService,
                             RoomService roomService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.roomService = roomService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("patients", patientService.findAll());
        return "patients";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("patient", new Patient());
        addDictionaries(model);
        return "patient-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Patient patient = patientService.findById(id);
        model.addAttribute("patient", patient);
        model.addAttribute("doctorId", patient.getDoctor() == null ? null : patient.getDoctor().getId());
        model.addAttribute("roomId", patient.getRoom() == null ? null : patient.getRoom().getId());
        addDictionaries(model);
        return "patient-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Patient patient,
                       @RequestParam(required = false) Long doctorId,
                       @RequestParam(required = false) Long roomId,
                       Model model) {
        try {
            patientService.save(patient, doctorId, roomId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("doctorId", doctorId);
            model.addAttribute("roomId", roomId);
            addDictionaries(model);
            return "patient-form";
        }
        return "redirect:/patients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        patientService.delete(id);
        return "redirect:/patients";
    }

    private void addDictionaries(Model model) {
        model.addAttribute("doctors", doctorService.findAll());
        model.addAttribute("rooms", roomService.findAll());
    }
}