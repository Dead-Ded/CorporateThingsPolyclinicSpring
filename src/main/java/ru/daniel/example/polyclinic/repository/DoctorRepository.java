package ru.daniel.example.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.daniel.example.polyclinic.model.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
}