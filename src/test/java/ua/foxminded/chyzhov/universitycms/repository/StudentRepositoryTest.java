package ua.foxminded.chyzhov.universitycms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import ua.foxminded.chyzhov.universitycms.entity.Student;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByGroupId_shouldReturnStudents_whenGroupIdExists() {

        List<Student> result = studentRepository.findByGroupId(1);

        assertFalse(result.isEmpty());
        assertEquals(2, result.size());

        boolean containsBrown = result.stream().anyMatch(s -> s.getUser().getLastName().equals("Brown"));
        boolean containsWilson = result.stream().anyMatch(s -> s.getUser().getLastName().equals("Wilson"));

        assertTrue(containsBrown && containsWilson);
    }

    @Test
    void findByGroupId_shouldReturnEmptyList_whenGroupIdDoesNotExist() {

        List<Student> result = studentRepository.findByGroupId(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByLastName_shouldReturnStudents_whenStudentsWithLastNameExist() {

        List<Student> result = studentRepository.findByLastName("Wilson");

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertEquals("charlie.wilson@university.ua", result.get(0).getUser().getEmail());
    }

    @Test
    void findByLastName_shouldReturnEmptyList_whenStudentsWithLastNameDoNotExist() {

        List<Student> result = studentRepository.findByLastName("Chyzhov");

        assertTrue(result.isEmpty());
    }

    @Test
    void findBySubjectId_shouldReturnStudents_whenSubjectIdExists() {

        List<Student> result = studentRepository.findBySubjectId(1);

        assertFalse(result.isEmpty());
        assertEquals(2, result.size());

        boolean containsBrown = result.stream().anyMatch(s -> s.getUser().getLastName().equals("Brown"));
        boolean containsWilson = result.stream().anyMatch(s -> s.getUser().getLastName().equals("Wilson"));

        assertTrue(containsBrown && containsWilson);
    }

    @Test
    void findBySubjectId_shouldReturnEmptyList_whenSubjectIdDoesNotExist() {

        List<Student> result = studentRepository.findBySubjectId(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void countByGroupId_shouldReturnCorrectStudentsQuantity_whenGroupIdExists() {

        int result = studentRepository.countByGroupId(1);

        assertEquals(2, result);
    }

    @Test
    void countByGroupId_shouldReturnZero_whenGroupIdDoesNotExist() {

        int result = studentRepository.countByGroupId(99);

        assertEquals(0, result);
    }

}
