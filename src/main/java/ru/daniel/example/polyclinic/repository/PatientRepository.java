package ru.daniel.example.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.daniel.example.polyclinic.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // SELECT COUNT(*) FROM patients WHERE room_id = ?
    long countByRoomId(Long roomId);

    // то же, но без учета самого пациента: WHERE room_id = ? AND id <> ?
    long countByRoomIdAndIdNot(Long roomId, Long id);
}