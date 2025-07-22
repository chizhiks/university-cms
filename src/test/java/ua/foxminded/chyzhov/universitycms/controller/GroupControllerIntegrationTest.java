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
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.service.*;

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
@WebMvcTest(GroupController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(username = "test@university.ua", password = "test123", authorities = {"ADMIN"})
public class GroupControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private SubjectService subjectService;

    @MockitoBean
    private FacultyService facultyService;

    @MockitoBean
    private StudentService studentService;

    private Group testGroup1;
    private Group testGroup2;
    private Faculty testFaculty;

    @BeforeEach
    void setUp() {

        testFaculty = new Faculty();
        testFaculty.setFacultyId(1);
        testFaculty.setFacultyName("Test Faculty");

        testGroup1 = new Group();
        testGroup1.setGroupId(1);
        testGroup1.setGroupName("Test Group 1");
        testGroup1.setFaculty(testFaculty);

        testGroup2 = new Group();
        testGroup2.setGroupId(2);
        testGroup2.setGroupName("Test Group 2");
        testGroup2.setFaculty(testFaculty);
    }

    @Test
    void createGroup_shouldReturnRedirect_whenValidGroupProvided() throws Exception {

        Group savedGroup = new Group();
        savedGroup.setGroupName("New Group");
        savedGroup.setFaculty(testFaculty);

        given(groupService.saveGroup(any(Group.class), any(Integer.class), eq(null), eq(null))).willReturn(savedGroup);

        mvc.perform(post("/api/groups")
                        .param("groupName", "New Group")
                        .param("facultyId", "1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/groups/" + savedGroup.getGroupId())));
    }

    @Test
    void updateGroup_shouldReturnRedirect_whenValidGroupProvided() throws Exception {

        testGroup1.setGroupName("Updated Group 1");

        given(groupService.updateGroup(any(Integer.class), any(Group.class), any(Integer.class), eq(null), eq(null))).willReturn(testGroup1);

        mvc.perform(put("/api/groups/1")
                        .param("groupName", "Updated Group 1")
                        .param("facultyId", "1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/api/groups/" + (testGroup1.getGroupId()))));
    }

    @Test
    void getAllGroups_shouldReturnGroupsView_whenGroupsExist() throws Exception {

        given(groupService.getAllGroups()).willReturn(Arrays.asList(testGroup1, testGroup2));

        mvc.perform(get("/api/groups"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("group/groups"))
                .andExpect(model().attributeExists("groups"))
                .andExpect(model().attribute("groups", hasSize(2)));
    }

    @Test
    void getGroupById_shouldReturnGroupView_whenGroupExists() throws Exception {

        given(groupService.getGroupById(1)).willReturn(Optional.of(testGroup1));

        mvc.perform(get("/api/groups/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("group/group"))
                .andExpect(model().attributeExists("group"))
                .andExpect(model().attribute("group", hasProperty("groupName", equalTo("Test Group 1"))));
    }

    @Test
    void deleteGroup_shouldReturnOk_whenGroupExists() throws Exception {

        int groupId = 1;

        doNothing().when(groupService).deleteGroupById(groupId);

        mvc.perform(delete("/api/groups/{id}", groupId))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/api/groups"))
                .andExpect(redirectedUrl("/api/groups"));

        verify(groupService, times(1)).deleteGroupById(groupId);
    }
}