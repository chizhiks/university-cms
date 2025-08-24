package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Room;
import ua.foxminded.chyzhov.universitycms.service.RoomService;

@Controller
@RequestMapping("/api/rooms")
@AllArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public String createRoom(@ModelAttribute Room room) {

        Room savedRoom = roomService.saveRoom(room);

        return "redirect:/api/rooms/" + savedRoom.getRoomId();
    }

    @PutMapping("/{id}")
    public String updateRoom(@PathVariable("id") int id, @ModelAttribute Room room) {

        roomService.updateRoom(id, room);

        return "redirect:/api/rooms/{id}";
    }

    @GetMapping
    public String getAllRooms(Model model) {

        model.addAttribute("rooms", roomService.getAllRooms());

        return "room/rooms";
    }

    @GetMapping("/{id}")
    public String getRoomById(@PathVariable("id") int id, Model model) {

        return roomService.getRoomById(id)
                .map(room -> {
                    model.addAttribute("room", room);
                    return "room/room";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteRoom(@PathVariable("id") int id) {

        roomService.deleteRoomById(id);

        return "redirect:/api/rooms";
    }

    @GetMapping("/new")
    public String getCreateRoomForm(Model model) {
        model.addAttribute("room", new Room());

        return "room/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditRoomForm(@PathVariable("id") int id, Model model) {
        return roomService.getRoomById(id).map(room -> {
                    model.addAttribute("room", room);

                    return "room/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteRoomForm(@PathVariable("id") int id, Model model) {
        return roomService.getRoomById(id).map(room -> {
                    model.addAttribute("room", room);
                    return "room/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
