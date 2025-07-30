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
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.entity.Role;
import ua.foxminded.chyzhov.universitycms.service.UserService;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(UserController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService userService;

    private User testUser1;
    private User testUser2;

    @BeforeEach
    void setUp() {

        testUser1 = new User();
        testUser1.setId(1L);
        testUser1.setEmail("testuser1@test.ua");
        testUser1.setFirstName("Firstname1");
        testUser1.setLastName("Lastname1");
        testUser1.setPassword("testpassword1");
        testUser1.setRole(Role.ADMIN);

        testUser2 = new User();
        testUser2.setId(2L);
        testUser2.setEmail("testuser2@test.ua");
        testUser2.setFirstName("Firstname2");
        testUser2.setLastName("Lastname2");
        testUser2.setPassword("testpassword2");
        testUser2.setRole(Role.ADMIN);
    }

    @Test
    void createUser_shouldReturnRedirect_whenValidUserProvided() throws Exception {

        User savedUser = new User();
        savedUser.setId(3L);
        savedUser.setEmail("newuser@test.ua");
        savedUser.setFirstName("Newfirstname");
        savedUser.setLastName("Newlastname");
        savedUser.setPassword("Newpassword");
        savedUser.setRole(Role.ADMIN);

        given(userService.saveUser(any(User.class))).willReturn(savedUser);

        mvc.perform(post("/api/users")
                        .param("email", "newuser@test.ua")
                        .param("firstName", "Newfirstname")
                        .param("lastName", "Newlastname")
                        .param("password", "Newpassword")
                        .param("role", "ADMIN"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/api/users/{\\d+}")));
    }

    @Test
    void updateUser_shouldReturnRedirect_whenValidUserProvided() throws Exception {

        testUser1.setFirstName("Updated First Name 1");
        testUser1.setLastName("Updated Last Name 1");

        given(userService.updateUser(any(Long.class), any(User.class))).willReturn("/api/users/" + testUser1.getId());

        mvc.perform(put("/api/users/1")
                        .param("firstName", "Updated First Name 1")
                        .param("lastName", "Updated Last Name 1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/users/" + testUser1.getId())));
    }

    @Test
    void getAllUsers_shouldReturnUsersView_whenUsersExist() throws Exception {

        given(userService.getAllUsers()).willReturn(Arrays.asList(testUser1, testUser2));

        mvc.perform(get("/api/users"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("user/users"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute("users", hasSize(2)));
    }

    @Test
    void getUserById_shouldReturnUserView_whenUserExists() throws Exception {

        given(userService.getUserById(1L)).willReturn(Optional.of(testUser1));

        mvc.perform(get("/api/users/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("user/user"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("user", hasProperty("firstName", equalTo("Firstname1"))))
                .andExpect(model().attribute("user", hasProperty("lastName", equalTo("Lastname1"))));
    }

    @Test
    void deleteUser_shouldReturnOk_whenUserExists() throws Exception {

        Long id = 1L;

        doNothing().when(userService).deleteUserById(id);

        mvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/users"))
                .andExpect(redirectedUrl("/api/users"));

        verify(userService, times(1)).deleteUserById(id);
    }
}