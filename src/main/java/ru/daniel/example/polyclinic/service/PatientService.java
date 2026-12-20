package ru.daniel.example.polyclinic.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.daniel.example.polyclinic.model.Patient;
import ru.daniel.example.polyclinic.model.Room;
import ru.daniel.example.polyclinic.repository.DoctorRepository;
import ru.daniel.example.polyclinic.repository.PatientRepository;
import ru.daniel.example.polyclinic.repository.RoomRepository;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final RoomRepository roomRepository;

    public PatientService(PatientRepository patientRepository,
                          DoctorRepository doctorRepository,
                          RoomRepository roomRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.roomRepository = roomRepository;
    }

    public List<Patient> findAll() {
        return patientRepository.findAll(Sort.by("fullName"));
    }

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациент не найден"));
    }

    @Transactional
    public void save(Patient patient, Long doctorId, Long roomId) {
        if (patient.getFullName() == null || patient.getFullName().isBlank()) {
            throw new IllegalArgumentException("ФИО пациента не может быть пустым");
        }

        // из формы приходят только id, достаём настоящие объекты из БД
        if (doctorId != null) {
            patient.setDoctor(doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Врач не найден")));
        } else {
            patient.setDoctor(null);
        }

        if (roomId != null) {
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Палата не найдена"));
            checkFreePlaces(patient, room);
            patient.setRoom(room);
        } else {
            patient.setRoom(null);
        }

        patientRepository.save(patient);
    }

    // бизнес-правило: пациентов в палате не больше, чем мест
    private void checkFreePlaces(Patient patient, Room room) {
        if (room.getCapacity() == null) {
            return;
        }
        long occupied;
        if (patient.getId() == null) {
            occupied = patientRepository.countByRoomId(room.getId());
        } else {
            // при редактировании сам пациент не считается
            occupied = patientRepository.countByRoomIdAndIdNot(room.getId(), patient.getId());
        }
        if (occupied >= room.getCapacity()) {
            throw new IllegalArgumentException("В палате " + room.getRoomNumber() + " нет свободных мест");
        }
    }

    @Transactional
    public void delete(Long id) {
        patientRepository.deleteById(id);
    }
}