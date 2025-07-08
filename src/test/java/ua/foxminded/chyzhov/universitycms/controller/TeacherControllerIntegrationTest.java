package ua.foxminded.chyzhov.universitycms.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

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

public class TeacherControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TeacherService teacherService;

    private Teacher testTeacher1;
    private Teacher testTeacher2;

    private Department testDepartment;

    @BeforeEach
    void setUp() {

        Person testPerson1 = new Person();
        testPerson1.setId(1L);
        testPerson1.setEmail("testperson1@test.ua");
        testPerson1.setFirstName("Firstname1");
        testPerson1.setLastName("Lastname1");
        testPerson1.setPassword("testpassword1");

        Department testDepartment = new Department();
        testDepartment.setDepartmentName("testdepartment");

        testTeacher1 = new Teacher();
        testTeacher1.setId(1L);
        testTeacher1.setPerson(testPerson1);
        testTeacher1.setPosition("position1");
        testTeacher1.setDepartment(testDepartment);

        Person testPerson2 = new Person();
        testPerson2.setId(2L);
        testPerson2.setEmail("testperson2@test.ua");
        testPerson2.setFirstName("Firstname2");
        testPerson2.setLastName("Lastname2");
        testPerson2.setPassword("testpassword2");

        testTeacher2 = new Teacher();
        testTeacher2.setId(2L);
        testTeacher2.setPerson(testPerson2);
        testTeacher2.setPosition("position2");
        testTeacher2.setDepartment(testDepartment);
    }

    @Test
    void createTeacher_shouldReturnRedirect_whenValidTeacherProvided() throws Exception {

        Person testPerson3 = new Person();
        testPerson3.setId(3L);
        testPerson3.setEmail("newperson@test.ua");
        testPerson3.setFirstName("NewFirstname");
        testPerson3.setLastName("NewLastname");
        testPerson3.setPassword("newpassword");

        Teacher savedTeacher = new Teacher();
        savedTeacher.setPerson(testPerson3);
        savedTeacher.setPosition("position3");
        savedTeacher.setDepartment(testDepartment);

        given(teacherService.saveTeacher(any(Teacher.class))).willReturn(savedTeacher);

        mvc.perform(post("/api/teachers")
                        .param("person.email", "newperson@test.ua")
                        .param("person.firstName", "NewFirstname")
                        .param("person.lastName", "NewLastname")
                        .param("person.password", "newpassword")
                        .param("position", "position3"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/teachers/{\\d+}")));
    }

    @Test
    void updateTeacher_shouldReturnRedirect_whenValidTeacherProvided() throws Exception {

        testTeacher1.setPosition("newposition");

        given(teacherService.updateTeacher(any(Long.class), any(Teacher.class))).willReturn(testTeacher1);

        mvc.perform(post("/api/teachers/1/update")
                        .param("position", "newposition"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/teachers/" + testTeacher1.getId())));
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
                .andExpect(model().attribute("teacher", hasProperty("person", hasProperty("firstName", equalTo("Firstname1")))));
    }

    @Test
    void deleteTeacher_shouldReturnOk_whenTeacherExists() throws Exception {

        Long teacherId = 1L;

        doNothing().when(teacherService).deleteTeacherById(teacherId);

        mvc.perform(delete("/api/teachers/{id}", teacherId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/teachers"))
                .andExpect(redirectedUrl("/teachers"));

        verify(teacherService, times(1)).deleteTeacherById(teacherId);
    }
}