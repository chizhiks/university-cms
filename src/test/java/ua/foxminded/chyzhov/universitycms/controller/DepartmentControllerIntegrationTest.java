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
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(DepartmentController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class DepartmentControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private FacultyService facultyService;

    @MockitoBean
    private TeacherService teacherService;

    private Department testDepartment1;
    private Department testDepartment2;
    private Faculty testFaculty;

    @BeforeEach
    void setUp() {

        testFaculty = new Faculty();
        testFaculty.setFacultyName("Test Faculty");

        testDepartment1 = new Department();
        testDepartment1.setDepartmentName("Test Department 1");
        testDepartment1.setFaculty(testFaculty);

        testDepartment2 = new Department();
        testDepartment2.setDepartmentName("Test Department 2");
        testDepartment2.setFaculty(testFaculty);
    }

    @Test
    void createDepartment_shouldReturnRedirect_whenValidDepartmentProvided() throws Exception {

        Department savedDepartment = new Department();
        savedDepartment.setDepartmentId(1);
        savedDepartment.setDepartmentName("New Department");
        savedDepartment.setFaculty(testFaculty);

        given(departmentService.saveDepartment(any(Department.class), any(Integer.class), eq(null))).willReturn(savedDepartment);

        mvc.perform(post("/api/departments")
                        .param("departmentId", "1")
                        .param("departmentName", "New Department")
                        .param("facultyId", "1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/api/departments/{\\d+}")));
    }

    @Test
    void updateDepartment_shouldReturnRedirect_whenValidDepartmentProvided() throws Exception {

        testDepartment1.setDepartmentName("Updated Department");

        given(departmentService.updateDepartment(any(Integer.class), any(Department.class), any(Integer.class), eq(null))).willReturn(testDepartment1);

        mvc.perform(put("/api/departments/1")
                        .param("departmentId", "1")
                        .param("departmentName", "Updated Department")
                        .param("facultyId", "1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/departments/" + (testDepartment1.getDepartmentId() + 1))));
    }

    @Test
    void getAllDepartments_shouldReturnDepartmentsView_whenDepartmentsExist() throws Exception {

        given(departmentService.getAllDepartments()).willReturn(Arrays.asList(testDepartment1, testDepartment2));

        mvc.perform(get("/api/departments"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("department/departments"))
                .andExpect(model().attributeExists("departments"))
                .andExpect(model().attribute("departments", hasSize(2)));
    }

    @Test
    void getDepartmentById_shouldReturnDepartmentView_whenDepartmentExists() throws Exception {

        given(departmentService.getDepartmentById(1)).willReturn(Optional.of(testDepartment1));

        mvc.perform(get("/api/departments/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("department/department"))
                .andExpect(model().attributeExists("department"))
                .andExpect(model().attribute("department", hasProperty("departmentName", equalTo("Test Department 1"))));
    }

    @Test
    void deleteDepartment_shouldReturnOk_whenDepartmentExists() throws Exception {

        int departmentId = 1;

        doNothing().when(departmentService).deleteDepartmentById(departmentId);

        mvc.perform(delete("/api/departments/{id}", departmentId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/departments"))
                .andExpect(redirectedUrl("/api/departments"));

        verify(departmentService, times(1)).deleteDepartmentById(departmentId);
    }
}