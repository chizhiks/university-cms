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
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Role;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;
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
@WebMvcTest(StudentController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private SubjectService subjectService;

    private Student testStudent1;
    private Student testStudent2;

    private Group testGroup;

    @BeforeEach
    void setUp() {

        User testUser1 = new User();
        testUser1.setId(1L);
        testUser1.setEmail("testuser1@test.ua");
        testUser1.setFirstName("Firstname1");
        testUser1.setLastName("Lastname1");
        testUser1.setPassword("testpassword1");
        testUser1.setRole(Role.STUDENT);

        Group testGroup = new Group();
        testGroup.setGroupName("testgroup");

        testStudent1 = new Student();
        testStudent1.setId(1L);
        testStudent1.setUser(testUser1);
        testStudent1.setGradeYear(1);
        testStudent1.setGroup(testGroup);

        User testUser2 = new User();
        testUser2.setId(2L);
        testUser2.setEmail("testuser2@test.ua");
        testUser2.setFirstName("Firstname2");
        testUser2.setLastName("Lastname2");
        testUser2.setPassword("testpassword2");
        testUser2.setRole(Role.STUDENT);

        testStudent2 = new Student();
        testStudent2.setId(2L);
        testStudent2.setUser(testUser2);
        testStudent2.setGradeYear(2);
        testStudent2.setGroup(testGroup);
    }

    @Test
    void createStudent_shouldReturnRedirect_whenValidStudentProvided() throws Exception {

        User testUser3 = new User();
        testUser3.setId(3L);
        testUser3.setEmail("newuser@test.ua");
        testUser3.setFirstName("NewFirstname");
        testUser3.setLastName("NewLastname");
        testUser3.setPassword("newpassword");
        testUser3.setRole(Role.STUDENT);

        Student savedStudent = new Student();
        savedStudent.setId(3L);
        savedStudent.setUser(testUser3);
        savedStudent.setGradeYear(2);
        savedStudent.setGroup(testGroup);

        given(studentService.saveStudent(any(Student.class), any(Long.class), any(Integer.class), eq(null))).willReturn(savedStudent);

        mvc.perform(post("/api/students")
                        .param("user.email", "newuser@test.ua")
                        .param("user.firstName", "NewFirstname")
                        .param("user.lastName", "NewLastname")
                        .param("user.password", "newpassword")
                        .param("userId", "3")
                        .param("groupId", "1")
                        .param("gradeYear", "2")
                        .param("user.role", "STUDENT"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/api/students/{\\d+}")));
    }

    @Test
    void updateStudent_shouldReturnRedirect_whenValidStudentProvided() throws Exception {

        testStudent1.setGradeYear(5);

        given(studentService.updateStudent(any(Long.class), any(Student.class), any(Integer.class), eq(null))).willReturn(testStudent1);

        mvc.perform(put("/api/students/1")
                        .param("gradeYear", "5"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/students/" + testStudent1.getId())));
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
                .andExpect(model().attribute("student", hasProperty("user", hasProperty("firstName", equalTo("Firstname1")))));
    }

    @Test
    void deleteStudent_shouldReturnOk_whenStudentExists() throws Exception {

        Long studentId = 1L;

        doNothing().when(studentService).deleteStudentById(studentId);

        mvc.perform(delete("/api/students/{id}", studentId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/students"))
                .andExpect(redirectedUrl("/api/students"));

        verify(studentService, times(1)).deleteStudentById(studentId);
    }
}