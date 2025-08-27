package ua.foxminded.chyzhov.universitycms.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.chyzhov.universitycms.config.SecurityConfiguration;
import ua.foxminded.chyzhov.universitycms.entity.Room;
import ua.foxminded.chyzhov.universitycms.service.RoomService;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(RoomController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class RoomControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RoomService roomService;

    private Room testRoom1;
    private Room testRoom2;

    @BeforeEach
    void setUp() {

        testRoom1 = new Room();
        testRoom1.setRoomNumber(101);
        testRoom1.setCapacity(110);

        testRoom2 = new Room();
        testRoom2.setRoomNumber(102);
        testRoom2.setCapacity(120);
    }

    @Test
    void createRoom_shouldReturnRedirect_whenValidRoomProvided() throws Exception {

        Room savedRoom = new Room();
        savedRoom.setRoomNumber(202);
        savedRoom.setCapacity(220);

        given(roomService.saveRoom(any(Room.class))).willReturn(savedRoom);

        mvc.perform(post("/api/rooms")
                        .param("roomNumber", "202")
                        .param("capacity", "220"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/api/rooms/{\\d+}")));
    }

    @Test
    void updateRoom_shouldReturnRedirect_whenValidRoomProvided() throws Exception {

        testRoom1.setRoomNumber(333);
        testRoom1.setCapacity(300);

        given(roomService.updateRoom(any(Integer.class), any(Room.class))).willReturn(testRoom1);

        mvc.perform(put("/api/rooms/1")
                        .param("roomNumber", "333")
                        .param("capacity", "300"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/rooms/" + (testRoom1.getRoomId() + 1))));
    }

    @Test
    void getAllRooms_shouldReturnRoomsView_whenRoomsExist() throws Exception {

        given(roomService.getAllRooms()).willReturn(Arrays.asList(testRoom1, testRoom2));

        mvc.perform(get("/api/rooms"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("room/rooms"))
                .andExpect(model().attributeExists("rooms"))
                .andExpect(model().attribute("rooms", hasSize(2)));
    }

    @Test
    void getRoomById_shouldReturnRoomView_whenRoomExists() throws Exception {

        given(roomService.getRoomById(1)).willReturn(Optional.of(testRoom1));

        mvc.perform(get("/api/rooms/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("room/room"))
                .andExpect(model().attributeExists("room"))
                .andExpect(model().attribute("room", hasProperty("roomNumber", equalTo(101))));
    }

    @Test
    void deleteRoom_shouldReturnOk_whenRoomExists() throws Exception {

        int roomId = 1;

        doNothing().when(roomService).deleteRoomById(roomId);

        mvc.perform(delete("/api/rooms/{id}", roomId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/rooms"))
                .andExpect(redirectedUrl("/api/rooms"));

        verify(roomService, times(1)).deleteRoomById(roomId);
    }
}