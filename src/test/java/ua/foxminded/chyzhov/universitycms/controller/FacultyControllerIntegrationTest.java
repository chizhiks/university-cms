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
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.GroupService;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(FacultyController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class FacultyControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private FacultyService facultyService;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private GroupService groupService;

    private Faculty testFaculty1;
    private Faculty testFaculty2;

    @BeforeEach
    void setUp() {

        testFaculty1 = new Faculty();
        testFaculty1.setFacultyName("Test Faculty 1");

        testFaculty2 = new Faculty();
        testFaculty2.setFacultyName("Test Faculty 2");
    }

    @Test
    void createFaculty_shouldReturnRedirect_whenValidFacultyProvided() throws Exception {

        Faculty savedFaculty = new Faculty();
        savedFaculty.setFacultyName("New Faculty");

        given(facultyService.saveFaculty(any(Faculty.class), eq(null), eq(null))).willReturn(savedFaculty);

        mvc.perform(post("/api/faculties")
                        .param("facultyName", "New Faculty"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/api/faculties/{\\d+}")));
    }

    @Test
    void updateFaculty_shouldReturnRedirect_whenValidFacultyProvided() throws Exception {

        testFaculty1.setFacultyName("Updated Faculty 1");

        given(facultyService.updateFaculty(any(Integer.class), any(Faculty.class), eq(null), eq(null))).willReturn(testFaculty1);

        mvc.perform(put("/api/faculties/1")
                        .param("facultyName", "Updated Faculty 1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/faculties/" + (testFaculty1.getFacultyId() + 1))));
    }

    @Test
    void getAllFaculties_shouldReturnFacultiesView_whenFacultiesExist() throws Exception {

        given(facultyService.getAllFaculties()).willReturn(Arrays.asList(testFaculty1, testFaculty2));

        mvc.perform(get("/api/faculties"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("faculty/faculties"))
                .andExpect(model().attributeExists("faculties"))
                .andExpect(model().attribute("faculties", hasSize(2)));
    }

    @Test
    void getFacultyById_shouldReturnFacultyView_whenFacultyExists() throws Exception {

        given(facultyService.getFacultyById(1)).willReturn(Optional.of(testFaculty1));

        mvc.perform(get("/api/faculties/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("faculty/faculty"))
                .andExpect(model().attributeExists("faculty"))
                .andExpect(model().attribute("faculty", hasProperty("facultyName", equalTo("Test Faculty 1"))));
    }

    @Test
    void deleteFaculty_shouldReturnOk_whenFacultyExists() throws Exception {

        int facultyId = 1;

        doNothing().when(facultyService).deleteFacultyById(facultyId);

        mvc.perform(delete("/api/faculties/{id}", facultyId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/faculties"))
                .andExpect(redirectedUrl("/api/faculties"));

        verify(facultyService, times(1)).deleteFacultyById(facultyId);
    }
}