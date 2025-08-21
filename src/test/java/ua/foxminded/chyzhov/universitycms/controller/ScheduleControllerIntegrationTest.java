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
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ScheduleController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class ScheduleControllerIntegrationTest {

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
    private ClassSession testClassSession1;
    private ClassSession testClassSession2;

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

        testClassSession1 = new ClassSession();
        testClassSession1.setSessionId(1);
        testClassSession1.setSessionType("LECTURE");
        testClassSession1.setSubject(testSubject);
        testClassSession1.setTeacher(testTeacher);
        testClassSession1.setGroup(testGroup);
        testClassSession1.setRoom(testRoom);
        testClassSession1.setStartTime(LocalTime.parse("09:00:00"));
        testClassSession1.setEndTime(LocalTime.parse("10:00:00"));
        testClassSession1.setDate(LocalDate.parse("2025-05-25"));
        testClassSession1.setRecurring(false);

        testClassSession2 = new ClassSession();
        testClassSession2.setSessionId(2);
        testClassSession2.setSessionType("SEMINAR");
        testClassSession2.setSubject(testSubject);
        testClassSession2.setTeacher(testTeacher);
        testClassSession2.setGroup(testGroup);
        testClassSession2.setRoom(testRoom);
        testClassSession2.setStartTime(LocalTime.parse("10:00:00"));
        testClassSession2.setEndTime(LocalTime.parse("11:00:00"));
        testClassSession2.setDate(LocalDate.parse("2025-05-26"));
        testClassSession2.setRecurring(true);
        testClassSession2.setRecurrenceType("WEEKLY");
        testClassSession2.setRecurrenceInterval(1);
        testClassSession2.setEndDate(LocalDate.parse("2025-06-26"));
    }

    @Test
    void getSchedule_shouldReturnScheduleView_withClassSession() throws Exception {

        List<ClassSession> classSessions = Arrays.asList(testClassSession1, testClassSession2);

        given(classSessionRepository.findAll()).willReturn(classSessions);

        mvc.perform(get("/api/schedule"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/schedule"))
                .andExpect(model().attributeExists("classSessions"))
                .andExpect(model().attribute("classSessions", hasSize(2)))
                .andExpect(model().attribute("classSessions", hasItem(testClassSession1)))
                .andExpect(model().attribute("classSessions", hasItem(testClassSession2)));
    }

    @Test
    void getSchedule_shouldReturnScheduleView_withEmptyList_whenClassSessionsNotExist() throws Exception {

        given(classSessionRepository.findAll()).willReturn(Collections.emptyList());

        mvc.perform(get("/api/schedule"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/schedule"))
                .andExpect(model().attributeExists("classSessions"))
                .andExpect(model().attribute("classSessions", hasSize(0)));
    }

    @Test
    void getSchedule_shouldReturnScheduleView_withSingleSession_whenClassSessionExists() throws Exception {

        List<ClassSession> classSessions = Arrays.asList(testClassSession1);

        given(classSessionRepository.findAll()).willReturn(classSessions);

        mvc.perform(get("/api/schedule"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/schedule"))
                .andExpect(model().attributeExists("classSessions"))
                .andExpect(model().attribute("classSessions", hasSize(1)))
                .andExpect(model().attribute("classSessions", hasItem(testClassSession1)));
    }

}
