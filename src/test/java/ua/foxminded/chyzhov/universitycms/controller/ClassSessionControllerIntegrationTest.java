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
import ua.foxminded.chyzhov.universitycms.entity.*;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;
import ua.foxminded.chyzhov.universitycms.service.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ClassSessionController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class ClassSessionControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClassSessionService classSessionService;

    @MockitoBean
    private ClassSessionRepository classSessionRepository;

    @MockitoBean
    private SubjectService subjectService;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private FacultyService facultyService;

    @MockitoBean
    private RoomService roomService;

    private Subject testSubject;
    private Teacher testTeacher;
    private Group testGroup;
    private Faculty testFaculty;
    private Room testRoom;
    private ClassSession testClassSession;

    @BeforeEach
    void setUp() {

        testSubject = new Subject();
        testSubject.setSubjectId(1);
        testSubject.setSubjectName("Test Subject 1");
        testSubject.setCredits(10);

        User testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("testuser1@test.ua");
        testUser.setFirstName("Firstname1");
        testUser.setLastName("Lastname1");
        testUser.setPassword("testpassword1");
        testUser.setRole(Role.TEACHER);

        Department testDepartment = new Department();
        testDepartment.setDepartmentName("testdepartment");

        testTeacher = new Teacher();
        testTeacher.setId(1L);
        testTeacher.setUser(testUser);
        testTeacher.setPosition("position1");
        testTeacher.setDepartment(testDepartment);

        testFaculty = new Faculty();
        testFaculty.setFacultyId(1);
        testFaculty.setFacultyName("Test Faculty");

        testGroup = new Group();
        testGroup.setGroupId(1);
        testGroup.setGroupName("Test Group 1");
        testGroup.setFaculty(testFaculty);

        testRoom = new Room();
        testRoom.setRoomId(1);
        testRoom.setRoomNumber(111);
        testRoom.setCapacity(100);

        testClassSession = new ClassSession();
        testClassSession.setSessionId(1);
        testClassSession.setSessionType("TestType");
        testClassSession.setSubject(testSubject);
        testClassSession.setTeacher(testTeacher);
        testClassSession.setGroup(testGroup);
        testClassSession.setRoom(testRoom);
        testClassSession.setStartTime(LocalTime.parse("09:00:00"));
        testClassSession.setEndTime(LocalTime.parse("10:00:00"));
        testClassSession.setDate(LocalDate.parse("2025-05-25"));
        testClassSession.setRecurring(false);
    }

    @Test
    void createClassSession_shouldReturnRedirect_whenValidClassSessionProvided() throws Exception {

        ClassSession savedSession = new ClassSession();
        savedSession.setSessionType("LECTURE");
        savedSession.setStartTime(LocalTime.parse("09:00:00"));
        savedSession.setEndTime(LocalTime.parse("18:00:00"));
        savedSession.setDate(LocalDate.parse("2025-05-25"));
        savedSession.setRecurring(false);


        given(classSessionService.saveClassSession(
                any(ClassSession.class),
                any(Integer.class),
                any(Long.class),
                any(Integer.class),
                any(Integer.class)))
                .willReturn(savedSession);

        mvc.perform(post("/api/classsessions")
                        .param("sessionId", "1")
                        .param("sessionType", "LECTURE")
                        .param("startTime", "09:00:00")
                        .param("endTime", "18:00:00")
                        .param("date", "2025-05-25")
                        .param("isRecurring", "false")
                        .param("subjectId", "1")
                        .param("teacherId", "1")
                        .param("groupId", "1")
                        .param("roomId", "1"))
                .andExpectAll(
                        status().is3xxRedirection(),
                        redirectedUrl("/api/classsessions/" + savedSession.getSessionId()));
    }

    @Test
    void updateClassSession_shouldReturnRedirect_whenValidClassSessionProvided() throws Exception {

        testClassSession.setSessionType("Updated SessionType");

        given(classSessionService.updateClassSession(any(Integer.class), any(ClassSession.class), any(Integer.class), any(Long.class), any(Integer.class), any(Integer.class))).willReturn(testClassSession);

        mvc.perform(put("/api/classsessions/1")
                        .param("sessionId", "1")
                        .param("sessionType", "Updated SessionType")
                        .param("startTime", "09:00:00")
                        .param("endTime", "10:00:00")
                        .param("date", "2025-05-25")
                        .param("isRecurring", "false")
                        .param("subjectId", "1")
                        .param("teacherId", "1")
                        .param("groupId", "1")
                        .param("roomId", "1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/classsessions/" + (testClassSession.getSessionId()))));
    }

    @Test
    void getClassSessionById_shouldReturnClassSessionView_whenClassSessionExists() throws Exception {

        given(classSessionService.getClassSessionById(1)).willReturn(Optional.of(testClassSession));

        mvc.perform(get("/api/classsessions/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("classSession/classSession"))
                .andExpect(model().attributeExists("classSession"))
                .andExpect(model().attribute("classSession", hasProperty("sessionType", equalTo("TestType"))));
    }

    @Test
    void deleteClassSession_shouldReturnOk_whenClassSessionExists() throws Exception {

        int classSessionId = 1;

        doNothing().when(classSessionService).deleteClassSessionById(classSessionId);

        mvc.perform(delete("/api/classsessions/{id}", classSessionId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/schedule"))
                .andExpect(redirectedUrl("/api/schedule"));

        verify(classSessionService, times(1)).deleteClassSessionById(classSessionId);
    }

    @Test
    void getClassSessions_shouldReturnListOfEvents_whenClassSessionExists() throws Exception {

        ClassSession recurringClassSession = new ClassSession();
        recurringClassSession.setSessionId(2);
        recurringClassSession.setSessionType("LECTURE");
        recurringClassSession.setSubject(testSubject);
        recurringClassSession.setTeacher(testTeacher);
        recurringClassSession.setGroup(testGroup);
        recurringClassSession.setRoom(testRoom);
        recurringClassSession.setStartTime(LocalTime.parse("10:00:00"));
        recurringClassSession.setEndTime(LocalTime.parse("11:00:00"));
        recurringClassSession.setDate(LocalDate.parse("2025-05-25"));
        recurringClassSession.setEndDate(LocalDate.parse("2025-06-25"));
        recurringClassSession.setRecurring(true);
        recurringClassSession.setRecurrenceType("WEEKLY");
        recurringClassSession.setRecurrenceInterval(1);

        List<ClassSession> classSessions = Arrays.asList(testClassSession, recurringClassSession);

        given(classSessionRepository.findAll()).willReturn(classSessions);

        mvc.perform(get("/api/classsessions"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0].id", equalTo(1)))
                .andExpect(jsonPath("$[0].title", containsString("Test Subject 1")))
                .andExpect(jsonPath("$[0].sessionType", equalTo("TestType")))
                .andExpect(jsonPath("$[0].teacher", containsString("Firstname1")))
                .andExpect(jsonPath("$[0].group", equalTo("Test Group 1")))
                .andExpect(jsonPath("$[0].room", equalTo("111")));
    }

}
