package ru.daniel.example.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.daniel.example.polyclinic.model.Room;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    // Spring Data строит запрос по имени метода: WHERE room_number = ?
    Optional<Room> findByRoomNumber(String roomNumber);
}