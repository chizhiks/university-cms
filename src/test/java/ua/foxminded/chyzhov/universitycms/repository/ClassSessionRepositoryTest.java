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

import ua.foxminded.chyzhov.universitycms.entity.ClassSession;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
@TestPropertySource(properties = { "spring.flyway.enabled=false" })
class ClassSessionRepositoryTest {

	@Autowired
	private ClassSessionRepository classSessionRepository;

	@Test
	void findBySubjectId_shouldReturnClassSessions_whenSubjectExists() {

		List<ClassSession> result = classSessionRepository.findBySubjectId(1);

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());

		ClassSession session = result.get(0);
		assertEquals("Mathematics", session.getSubject().getSubjectName());
	}

	@Test
	void findBySubjectId_shouldReturnEmptyList_whenSubjectDoesNotExist() {

		List<ClassSession> result = classSessionRepository.findBySubjectId(99);

		assertTrue(result.isEmpty());
	}

	@Test
	void findByTeacherId_shouldReturnClassSessions_whenTeacherIdExists() {

		List<ClassSession> result = classSessionRepository.findByTeacherId(1L);

		assertFalse(result.isEmpty());
		assertEquals(3, result.size());
	}

	@Test
	void findByTeacherId_shouldReturnEmptyList_whenTeacherIdDoesNotExist() {

		List<ClassSession> result = classSessionRepository.findByTeacherId(99L);

		assertTrue(result.isEmpty());
	}

	@Test
	void findByGroupId_shouldReturnClassSessions_whenGroupIdExists() {

		List<ClassSession> result = classSessionRepository.findByGroupId(1);

		assertFalse(result.isEmpty());
		assertEquals(3, result.size());
	}

	@Test
	void findByGroupId_shouldReturnEmptyList_whenGroupIdDoesNotExist() {

		List<ClassSession> result = classSessionRepository.findByGroupId(99);

		assertTrue(result.isEmpty());
	}

	@Test
	void findByTeacherAndDayOfWeek_shouldReturnClassSessions_whenTeacherAndDayExist() {

		List<ClassSession> result = classSessionRepository.findByTeacherAndDayOfWeek(1L, "MONDAY");

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());

		assertEquals("MONDAY", result.get(0).getTimeSlot().getDayOfWeek());
		assertEquals(1L, result.get(0).getTeacher().getId());
	}

	@Test
	void findByTeacherAndDayOfWeek_shouldReturnEmptyList_whenTeacherExistsButDayDoesNot() {

		List<ClassSession> result = classSessionRepository.findByTeacherAndDayOfWeek(1L, "SATURDAY");

		assertTrue(result.isEmpty());
	}

	@Test
	void findByGroupAndDayOfWeek_shouldReturnClassSessions_whenGroupAndDayExist() {

		List<ClassSession> result = classSessionRepository.findByGroupAndDayOfWeek(1, "MONDAY");

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());

		assertEquals("MONDAY", result.get(0).getTimeSlot().getDayOfWeek());
		assertEquals(1, result.get(0).getGroup().getGroupId());
	}

	@Test
	void findByGroupAndDayOfWeek_shouldReturnEmptyList_whenGroupExistsButDayDoesNot() {

		List<ClassSession> result = classSessionRepository.findByGroupAndDayOfWeek(1, "SATURDAY");

		assertTrue(result.isEmpty());
	}

	@Test
	void findByRoomId_shouldReturnClassSessions_whenRoomExists() {

		List<ClassSession> result = classSessionRepository.findByRoomId(1);

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());

		assertEquals(1, result.get(0).getRoom().getRoomId());
	}

	@Test
	void findByTimeSlotId_shouldReturnClassSessions_whenTimeSlotExists() {

		List<ClassSession> result = classSessionRepository.findByTimeSlotId(1);

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());

		assertEquals(1, result.get(0).getTimeSlot().getTimeSlotId());
	}
}