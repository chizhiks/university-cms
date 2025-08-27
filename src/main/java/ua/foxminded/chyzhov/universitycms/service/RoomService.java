package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.*;
import ua.foxminded.chyzhov.universitycms.repository.*;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    @Transactional
    public Room saveRoom(Room room) {

        if (roomRepository.existsByRoomNumber(room.getRoomNumber())) {
            logger.error("Room with number: " + room.getRoomNumber() + " already exists");
            throw new RuntimeException("Room with number: " + room.getRoomNumber() + " already exists");
        }

        Room savedRoom = roomRepository.save(room);

        logger.info("Room with id: {} was successfully saved", savedRoom.getRoomId());

        return savedRoom;
    }

    public List<Room> getAllRooms() {

        List<Room> rooms = roomRepository.findAll();

        logger.info("{} rooms were found", rooms.size());

        return rooms;
    }

    public Optional<Room> getRoomById(int id) {

        Optional<Room> room = roomRepository.findById(id);

        if (room.isPresent()) {
            logger.info("Room with id: {} was successfully found", id);
        } else {
            logger.warn("Room witn id: {} not found", id);
        }

        return room;
    }

    @Transactional
    public Room updateRoom(int id, Room roomDetails) {

        Optional<Room> optionalRoom = roomRepository.findById(id);

        if (optionalRoom.isEmpty()) {
            logger.error("Room with id: {} not found", id);
            throw new RuntimeException("Room with id: " + id + " not found");
        }

        Room room = optionalRoom.get();

        logger.info("Room with id: {} was successfully found to update", room.getRoomId());

        room.setRoomNumber(roomDetails.getRoomNumber());
        room.setCapacity(roomDetails.getCapacity());

        Room updatedRoom = roomRepository.save(room);

        logger.info("Room with id: {} was successfully updated", room.getRoomId());

        return updatedRoom;
    }

    @Transactional
    public void deleteRoomById(int id) {

        Optional<Room> roomOptional = roomRepository.findById(id);

        if (!roomRepository.existsById(id)) {
            logger.error("Room with id: {} not found", id);
            throw new RuntimeException("Room with id: " + id + " not found");
        }

        Room room = roomOptional.get();

        clearClassSessions(room);

        roomRepository.deleteById(id);

        logger.info("Room with id: {} was successfully deleted", id);
    }

    private void clearClassSessions(Room room) {

        if (room.getClassSessions() != null && !room.getClassSessions().isEmpty()) {
            for (ClassSession classSession : room.getClassSessions()) {
                classSession.setRoom(null);
            }

            room.getClassSessions().clear();
        }
    }

}
