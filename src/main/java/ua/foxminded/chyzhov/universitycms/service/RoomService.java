package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.foxminded.chyzhov.universitycms.entity.*;
import ua.foxminded.chyzhov.universitycms.repository.*;

import java.util.List;

@Service
@AllArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    public List<Room> getAllRooms() {

        List<Room> rooms = roomRepository.findAll();

        logger.info("{} rooms were found", rooms.size());

        return rooms;
    }

}
