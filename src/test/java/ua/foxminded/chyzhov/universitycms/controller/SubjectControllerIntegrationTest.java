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
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(SubjectController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class SubjectControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SubjectService subjectService;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private StudentService studentService;

    private Subject testSubject1;
    private Subject testSubject2;

    @BeforeEach
    void setUp() {

        testSubject1 = new Subject();
        testSubject1.setSubjectName("Test Subject 1");
        testSubject1.setCredits(10);

        testSubject2 = new Subject();
        testSubject2.setSubjectName("Test Subject 2");
        testSubject2.setCredits(20);
    }

    @Test
    void createSubject_shouldReturnRedirect_whenValidSubjectProvided() throws Exception {

        Subject savedSubject = new Subject();
        savedSubject.setSubjectName("New Subject");
        savedSubject.setCredits(30);

        given(subjectService.saveSubject(any(Subject.class), eq(null), eq(null), eq(null)))
                .willReturn(savedSubject);

        mvc.perform(post("/api/subjects")
                        .param("subjectName", "New Subject")
                        .param("credits", "30"))
                .andExpectAll(
                        status().is3xxRedirection(),
                        redirectedUrl("/api/subjects/" + savedSubject.getSubjectId()));
    }

    @Test
    void updateSubject_shouldReturnRedirect_whenValidSubjectProvided() throws Exception {

        testSubject1.setSubjectName("Updated Subject 1");

        given(subjectService.updateSubject(any(Integer.class), any(Subject.class), any(List.class), any(List.class), any(List.class))).willReturn(testSubject1);

        mvc.perform(put("/api/subjects/1")
                        .param("subjectName", "Updated Subject 1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/subjects/" + (testSubject1.getSubjectId() + 1))));
    }

    @Test
    void getAllSubjects_shouldReturnSubjectsView_whenSubjectsExist() throws Exception {

        given(subjectService.getAllSubjects()).willReturn(Arrays.asList(testSubject1, testSubject2));

        mvc.perform(get("/api/subjects"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("subject/subjects"))
                .andExpect(model().attributeExists("subjects"))
                .andExpect(model().attribute("subjects", hasSize(2)));
    }

    @Test
    void getSubjectById_shouldReturnSubjectView_whenSubjectExists() throws Exception {

        given(subjectService.getSubjectById(1)).willReturn(Optional.of(testSubject1));

        mvc.perform(get("/api/subjects/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("subject/subject"))
                .andExpect(model().attributeExists("subject"))
                .andExpect(model().attribute("subject", hasProperty("subjectName", equalTo("Test Subject 1"))));
    }

    @Test
    void deleteSubject_shouldReturnOk_whenSubjectExists() throws Exception {

        int subjectId = 1;

        doNothing().when(subjectService).deleteSubjectById(subjectId);

        mvc.perform(delete("/api/subjects/{id}", subjectId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/subjects"))
                .andExpect(redirectedUrl("/api/subjects"));

        verify(subjectService, times(1)).deleteSubjectById(subjectId);
    }
}