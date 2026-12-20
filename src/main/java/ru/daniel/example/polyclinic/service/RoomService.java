package ru.daniel.example.polyclinic.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.daniel.example.polyclinic.model.Room;
import ru.daniel.example.polyclinic.repository.PatientRepository;
import ru.daniel.example.polyclinic.repository.RoomRepository;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final PatientRepository patientRepository;

    public RoomService(RoomRepository roomRepository, PatientRepository patientRepository) {
        this.roomRepository = roomRepository;
        this.patientRepository = patientRepository;
    }

    public List<Room> findAll() {
        return roomRepository.findAll(Sort.by("roomNumber"));
    }

    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Палата не найдена"));
    }

    @Transactional
    public void save(Room room) {
        if (room.getRoomNumber() == null || room.getRoomNumber().isBlank()) {
            throw new IllegalArgumentException("Номер палаты не может быть пустым");
        }
        if (room.getCapacity() != null && room.getCapacity() < 0) {
            throw new IllegalArgumentException("Вместимость не может быть отрицательной");
        }

        // номер палаты должен быть уникальным
        Optional<Room> withSameNumber = roomRepository.findByRoomNumber(room.getRoomNumber());
        if (withSameNumber.isPresent() && !withSameNumber.get().getId().equals(room.getId())) {
            throw new IllegalArgumentException("Палата с номером " + room.getRoomNumber() + " уже существует");
        }

        // нельзя сделать вместимость меньше числа пациентов, которые уже лежат в палате
        if (room.getId() != null && room.getCapacity() != null) {
            long occupied = patientRepository.countByRoomId(room.getId());
            if (room.getCapacity() < occupied) {
                throw new IllegalArgumentException("В палате уже " + occupied + " пациент(ов), такую вместимость поставить нельзя");
            }
        }

        roomRepository.save(room);
    }

    @Transactional
    public void delete(Long id) {
        // у пациентов ссылка на палату обнулится за счет ON DELETE SET NULL в БД
        roomRepository.deleteById(id);
    }
}