package ru.daniel.example.polyclinic.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.daniel.example.polyclinic.model.Doctor;
import ru.daniel.example.polyclinic.repository.DoctorRepository;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll(Sort.by("fullName"));
    }

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Врач не найден"));
    }

    @Transactional
    public void save(Doctor doctor) {
        if (doctor.getFullName() == null || doctor.getFullName().isBlank()) {
            throw new IllegalArgumentException("ФИО врача не может быть пустым");
        }
        doctorRepository.save(doctor);
    }

    @Transactional
    public void delete(Long id) {
        // у пациентов ссылка на врача обнулится за счет ON DELETE SET NULL в БД
        doctorRepository.deleteById(id);
    }
}