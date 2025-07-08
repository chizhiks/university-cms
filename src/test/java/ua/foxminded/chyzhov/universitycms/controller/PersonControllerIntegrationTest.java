package ua.foxminded.chyzhov.universitycms.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.service.PersonService;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(PersonController.class)
public class PersonControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PersonService personService;

    private Person testPerson1;
    private Person testPerson2;

    @BeforeEach
    void setUp() {

        testPerson1 = new Person();
        testPerson1.setId(1L);
        testPerson1.setEmail("testperson1@test.ua");
        testPerson1.setFirstName("Firstname1");
        testPerson1.setLastName("Lastname1");
        testPerson1.setPassword("testpassword1");

        testPerson2 = new Person();
        testPerson2.setId(2L);
        testPerson2.setEmail("testperson2@test.ua");
        testPerson2.setFirstName("Firstname2");
        testPerson2.setLastName("Lastname2");
        testPerson2.setPassword("testpassword2");
    }

    @Test
    void createPerson_shouldReturnRedirect_whenValidPersonProvided() throws Exception {

        Person savedPerson = new Person();
        savedPerson.setEmail("newperson@test.ua");
        savedPerson.setFirstName("Newfirstname");
        savedPerson.setLastName("Newlastname");
        savedPerson.setPassword("Newpassword");

        given(personService.savePerson(any(Person.class))).willReturn(savedPerson);

        mvc.perform(post("/api/persons")
                        .param("email", "newperson@test.ua")
                        .param("firstName", "Newfirstname")
                        .param("lastName", "Newlastname")
                        .param("password", "Newpassword"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrlPattern("/persons/{\\d+}")));
    }

    @Test
    void updatePerson_shouldReturnRedirect_whenValidPersonProvided() throws Exception {

        testPerson1.setFirstName("Updated First Name 1");
        testPerson1.setLastName("Updated Last Name 1");

        given(personService.updatePerson(any(Long.class), any(Person.class))).willReturn(testPerson1);

        mvc.perform(post("/api/persons/1/update")
                        .param("firstName", "Updated First Name 1")
                        .param("lastName", "Updated Last Name 1"))
                .andExpectAll((status().is3xxRedirection()),
                        (redirectedUrl("/persons/" + testPerson1.getId())));
    }

    @Test
    void getAllPersons_shouldReturnPersonsView_whenPersonsExist() throws Exception {

        given(personService.getAllPersons()).willReturn(Arrays.asList(testPerson1, testPerson2));

        mvc.perform(get("/api/persons"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("person/persons"))
                .andExpect(model().attributeExists("persons"))
                .andExpect(model().attribute("persons", hasSize(2)));
    }

    @Test
    void getPersonById_shouldReturnPersonView_whenPersonExists() throws Exception {

        given(personService.getPersonById(1L)).willReturn(Optional.of(testPerson1));

        mvc.perform(get("/api/persons/1"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("person/person"))
                .andExpect(model().attributeExists("person"))
                .andExpect(model().attribute("person", hasProperty("firstName", equalTo("Firstname1"))))
                .andExpect(model().attribute("person", hasProperty("lastName", equalTo("Lastname1"))));
    }

    @Test
    void deletePerson_shouldReturnOk_whenPersonExists() throws Exception {

        Long id = 1L;

        doNothing().when(personService).deletePersonById(id);

        mvc.perform(delete("/api/persons/{id}", id))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/persons"))
                .andExpect(redirectedUrl("/persons"));

        verify(personService, times(1)).deletePersonById(id);
    }
}