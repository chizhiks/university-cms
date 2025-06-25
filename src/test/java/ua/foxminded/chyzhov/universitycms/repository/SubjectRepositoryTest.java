package ua.foxminded.chyzhov.universitycms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import ua.foxminded.chyzhov.universitycms.entity.Subject;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
@TestPropertySource(properties = { "spring.flyway.enabled=false" })
class SubjectRepositoryTest {

	@Autowired
	private SubjectRepository subjectRepository;

	@Test
	void findByGroupId_shouldReturnSubjects_whenGroupIdExists() {

		List<Subject> result = subjectRepository.findByGroupId(1);

		assertFalse(result.isEmpty());
		assertEquals(3, result.size());

		boolean containsMathematics = result.stream().anyMatch(s -> s.getSubjectName().equals("Mathematics"));
		boolean containsPhysics = result.stream().anyMatch(s -> s.getSubjectName().equals("Physics"));
		boolean containsProgramming = result.stream().anyMatch(s -> s.getSubjectName().equals("Programming"));

		assertTrue(containsMathematics && containsPhysics && containsProgramming);
	}

	@Test
	void findByGroupId_shouldReturnEmptyList_whenGroupIdDoesNotExist() {

		List<Subject> result = subjectRepository.findByGroupId(99);

		assertTrue(result.isEmpty());
	}

	@Test
	void findByTeacherId_shouldReturnSubjects_whenTeacherIdExists() {

		List<Subject> result = subjectRepository.findByTeacherId(1L);

		assertFalse(result.isEmpty());
		assertEquals(2, result.size());

		boolean containsMathematics = result.stream().anyMatch(s -> s.getSubjectName().equals("Mathematics"));
		boolean containsProgramming = result.stream().anyMatch(s -> s.getSubjectName().equals("Programming"));

		assertTrue(containsMathematics && containsProgramming);
	}

	@Test
	void findByTeacherId_shouldReturnEmptyList_whenTeacherIdDoesNotExist() {

		List<Subject> result = subjectRepository.findByTeacherId(99L);

		assertTrue(result.isEmpty());
	}

}
