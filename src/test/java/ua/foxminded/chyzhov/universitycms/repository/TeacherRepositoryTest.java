package ua.foxminded.chyzhov.universitycms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import ua.foxminded.chyzhov.universitycms.entity.Teacher;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findByLastName_shouldReturnTeachers_whenTeacherWithLastNameExists() {

        List<Teacher> result = teacherRepository.findByLastName("Smith");

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertEquals("jane.smith@university.ua", result.get(0).getUser().getEmail());
    }

    @Test
    void findByLastName_shouldReturnEmptyList_whenTeacherWithLastNameDoesNotExist() {

        List<Teacher> result = teacherRepository.findByLastName("Chyzhov");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDepartmentId_shouldReturnTeachers_whenDepartmentIdExists() {

        List<Teacher> result = teacherRepository.findByDepartmentId(1);

        assertFalse(result.isEmpty());
        assertEquals(2, result.size());

        boolean containsDoe = result.stream().anyMatch(t -> t.getUser().getLastName().equals("Doe"));
        boolean containsSmith = result.stream().anyMatch(t -> t.getUser().getLastName().equals("Smith"));

        assertTrue(containsDoe && containsSmith);
    }

    @Test
    void findByDepartmentId_shouldReturnEmptyList_whenDepartmentIdDoesNotExist() {

        List<Teacher> result = teacherRepository.findByDepartmentId(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void findBySubjectId_shouldReturnTeachers_whenSubjectIdExists() {

        List<Teacher> result = teacherRepository.findBySubjectId(1);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertEquals("john.doe@university.ua", result.get(0).getUser().getEmail());
    }

    @Test
    void findBySubjectId_shouldReturnEmptyList_whenSubjectIdDoesNotExist() {

        List<Teacher> result = teacherRepository.findBySubjectId(99);

        assertTrue(result.isEmpty());
    }

}
