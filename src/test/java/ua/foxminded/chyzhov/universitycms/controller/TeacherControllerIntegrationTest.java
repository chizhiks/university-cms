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
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.entity.Role;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;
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
@WebMvcTest(TeacherController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class TeacherControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private SubjectService subjectService;

    private Teacher testTeacher1;
    private Teacher testTeacher2;

    private Department testDepartment;

    @BeforeEach
    void setUp() {

        User testUser1 = new User();
        testUser1.setId(1L);
        testUser1.setEmail("testuser1@test.ua");
        testUser1.setFirstName("Firstname1");
        testUser1.setLastName("Lastname1");
        testUser1.setPassword("testpassword1");
        testUser1.setRole(Role.TEACHER);

        Department testDepartment = new Department();
        testDepartment.setDepartmentName("testdepartment");

        testTeacher1 = new Teacher();
        testTeacher1.setId(1L);
        testTeacher1.setUser(testUser1);
        testTeacher1.setPosition("position1");
        testTeacher1.setDepartment(testDepartment);

        User testUser2 = new User();
        testUser2.setId(2L);
        testUser2.setEmail("testuser2@test.ua");
        testUser2.setFirstName("Firstname2");
        testUser2.setLastName("Lastname2");
        testUser2.setPassword("testpassword2");
        testUser2.setRole(Role.TEACHER);

        testTeacher2 = new Teacher();
        testTeacher2.setId(2L);
        testTeacher2.setUser(testUser2);
        testTeacher2.setPosition("position2");
        testTeacher2.setDepartment(testDepartment);
    }

    @Test
    void createTeacher_shouldReturnRedirect_whenValidTeacherProvided() throws Exception {

        User testUser3 = new User();
        testUser3.setId(3L);
        testUser3.setEmail("newuser@test.ua");
        testUser3.setFirstName("NewFirstname");
        testUser3.setLastName("NewLastname");
        testUser3.setPassword("newpassword");
        testUser3.setRole(Role.TEACHER);

        Teacher savedTeacher = new Teacher();
        savedTeacher.setUser(testUser3);
        savedTeacher.setPosition("position3");
        savedTeacher.setDepartment(testDepartment);

        given(teacherService.saveTeacher(any(Teacher.class), any(Long.class), any(Integer.class), eq(null))).willReturn(savedTeacher);

        mvc.perform(post("/api/teachers")
                        .param("position", "position3")
                        .param("userId", "3")
                        .param("departmentId", "1")
                        .param("user.email", "newuser@test.ua")
                        .param("user.firstName", "NewFirstname")
                        .param("user.lastName", "NewLastname")
                        .param("user.password", "newpassword")
                        .param("user.role", "TEACHER"))
                .andExpectAll(
                        status().is3xxRedirection(),
                        redirectedUrlPattern("/api/teachers/{\\d+}")
                );
    }

    @Test
    void updateTeacher_shouldReturnRedirect_whenValidTeacherProvided() throws Exception {

        testTeacher1.setPosition("newposition");

        given(teacherService.updateTeacher(any(Long.class), any(Teacher.class), any(Integer.class), eq(null))).willReturn(testTeacher1);

        mvc.perform(put("/api/teachers/1")
                        .param("position", "newposition"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/teachers/" + testTeacher1.getId())));
    }

    @Test
    void getAllTeachers_shouldReturnTeachersView_whenTeachersExist() throws Exception {

        given(teacherService.getAllTeachers()).willReturn(Arrays.asList(testTeacher1, testTeacher2));

        mvc.perform(get("/api/teachers"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("teacher/teachers"))
                .andExpect(model().attributeExists("teachers"))
                .andExpect(model().attribute("teachers", hasSize(2)));
    }

    @Test
    void getTeacherById_shouldReturnTeacherView_whenTeacherExists() throws Exception {

        given(teacherService.getTeacherById(1L)).willReturn(Optional.of(testTeacher1));

        mvc.perform(get("/api/teachers/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("teacher/teacher"))
                .andExpect(model().attributeExists("teacher"))
                .andExpect(model().attribute("teacher", hasProperty("user", hasProperty("firstName", equalTo("Firstname1")))));
    }

    @Test
    void deleteTeacher_shouldReturnOk_whenTeacherExists() throws Exception {

        Long teacherId = 1L;

        doNothing().when(teacherService).deleteTeacherById(teacherId);

        mvc.perform(delete("/api/teachers/{id}", teacherId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/teachers"))
                .andExpect(redirectedUrl("/api/teachers"));

        verify(teacherService, times(1)).deleteTeacherById(teacherId);
    }
}