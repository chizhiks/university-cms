package ua.foxminded.chyzhov.universitycms.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.service.StudentService;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(StudentController.class)

public class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StudentService studentService;

    private Student testStudent1;
    private Student testStudent2;

    private Group testGroup;

    @BeforeEach
    void setUp() {

        Person testPerson1 = new Person();
        testPerson1.setId(1L);
        testPerson1.setEmail("testperson1@test.ua");
        testPerson1.setFirstName("Firstname1");
        testPerson1.setLastName("Lastname1");
        testPerson1.setPassword("testpassword1");

        Group testGroup = new Group();
        testGroup.setGroupName("testgroup");

        testStudent1 = new Student();
        testStudent1.setId(1L);
        testStudent1.setPerson(testPerson1);
        testStudent1.setGradeYear(1);
        testStudent1.setGroup(testGroup);

        Person testPerson2 = new Person();
        testPerson2.setId(2L);
        testPerson2.setEmail("testperson2@test.ua");
        testPerson2.setFirstName("Firstname2");
        testPerson2.setLastName("Lastname2");
        testPerson2.setPassword("testpassword2");

        testStudent2 = new Student();
        testStudent2.setId(2L);
        testStudent2.setPerson(testPerson2);
        testStudent2.setGradeYear(2);
        testStudent2.setGroup(testGroup);
    }

    @Test
    void createStudent_shouldReturnRedirect_whenValidStudentProvided() throws Exception {

        Person testPerson3 = new Person();
        testPerson3.setId(3L);
        testPerson3.setEmail("newperson@test.ua");
        testPerson3.setFirstName("NewFirstname");
        testPerson3.setLastName("NewLastname");
        testPerson3.setPassword("newpassword");

        Student savedStudent = new Student();
        savedStudent.setPerson(testPerson3);
        savedStudent.setGradeYear(2);
        savedStudent.setGroup(testGroup);

        given(studentService.saveStudent(any(Student.class))).willReturn(savedStudent);

        mvc.perform(post("/api/students")
                        .param("person.email", "newperson@test.ua")
                        .param("person.firstName", "NewFirstname")
                        .param("person.lastName", "NewLastname")
                        .param("person.password", "newpassword")
                        .param("gradeYear", "2"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/students/{\\d+}")));
    }

    @Test
    void updateStudent_shouldReturnRedirect_whenValidStudentProvided() throws Exception {

        testStudent1.setGradeYear(5);

        given(studentService.updateStudent(any(Long.class), any(Student.class))).willReturn(testStudent1);

        mvc.perform(post("/api/students/1/update")
                        .param("gradeYear", "5"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/students/" + testStudent1.getId())));
    }

    @Test
    void getAllStudents_shouldReturnStudentsView_whenStudentsExist() throws Exception {

        given(studentService.getAllStudents()).willReturn(Arrays.asList(testStudent1, testStudent2));

        mvc.perform(get("/api/students"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("student/students"))
                .andExpect(model().attributeExists("students"))
                .andExpect(model().attribute("students", hasSize(2)));
    }

    @Test
    void getStudentById_shouldReturnStudentView_whenStudentExists() throws Exception {

        given(studentService.getStudentById(1L)).willReturn(Optional.of(testStudent1));

        mvc.perform(get("/api/students/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("student/student"))
                .andExpect(model().attributeExists("student"))
                .andExpect(model().attribute("student", hasProperty("person", hasProperty("firstName", equalTo("Firstname1")))));
    }

    @Test
    void deleteStudent_shouldReturnOk_whenStudentExists() throws Exception {

        Long studentId = 1L;

        doNothing().when(studentService).deleteStudentById(studentId);

        mvc.perform(delete("/api/students/{id}", studentId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/students"))
                .andExpect(redirectedUrl("/students"));

        verify(studentService, times(1)).deleteStudentById(studentId);
    }
}