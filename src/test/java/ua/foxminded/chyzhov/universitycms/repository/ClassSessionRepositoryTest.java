package ua.foxminded.chyzhov.universitycms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import ua.foxminded.chyzhov.universitycms.entity.ClassSession;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.entity.Room;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.entity.TimeSlot;

@DataJpaTest
@TestPropertySource(locations = "classpath:application.yml")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClassSessionRepositoryTest {

	@Autowired
	private TestEntityManager entityManager;

	@Autowired
	private ClassSessionRepository classSessionRepository;

	private Subject subject;
	private Person person;
	private Teacher teacher;
	private Group group;
	private Room room;
	private TimeSlot timeSlot;
	private ClassSession classSession;

	@BeforeEach
	void setUp() {
		// 1. Створюємо та зберігаємо Subject
		subject = new Subject();
		subject.setSubjectName("Mathematics");
		subject = entityManager.persistAndFlush(subject);

		// 2. Створюємо та зберігаємо Person
		person = new Person();
		// НЕ встановлюємо ID вручну, якщо він генерується базою даних!
		person.setFirstName("John");
		person.setLastName("Doe");
		person.setEmail("john.doe@university.ua");
		person.setPassword("password123");
		person = entityManager.persistAndFlush(person); // Зберігаємо Person

		// 3. Створюємо та зберігаємо Teacher, використовуючи збережений Person
		teacher = new Teacher();
		teacher.setPerson(person); // Встановлюємо збережений Person
		teacher.setPosition("Professor");
		teacher = entityManager.persistAndFlush(teacher); // Зберігаємо Teacher

		// 4. Створюємо та зберігаємо Group
		group = new Group();
		group.setGroupName("CS-101");
		group = entityManager.persistAndFlush(group);

		// 5. Створюємо та зберігаємо Room
		room = new Room();
		room.setRoomNumber(101);
		room = entityManager.persistAndFlush(room);

		// 6. Створюємо та зберігаємо TimeSlot
		timeSlot = new TimeSlot();
		timeSlot.setDayOfWeek("MONDAY");
		timeSlot.setStartTime(LocalTime.parse("09:00"));
		timeSlot.setEndTime(LocalTime.parse("10:30"));
		timeSlot = entityManager.persistAndFlush(timeSlot);

		// 7. Створюємо та зберігаємо ClassSession, використовуючи всі збережені
		// залежності
		classSession = new ClassSession();
		classSession.setSessionType("LECTURE");
		classSession.setSubject(subject);
		classSession.setTeacher(teacher);
		classSession.setGroup(group);
		classSession.setRoom(room);
		classSession.setTimeSlot(timeSlot);
		classSession = entityManager.persistAndFlush(classSession);

		entityManager.clear(); // Очищаємо контекст, щоб наступні запити йшли безпосередньо в БД
	}

	@Test
	void findBySubjectId_shouldReturnClassSessions_whenSubjectExists() {

		List<ClassSession> result = classSessionRepository.findBySubjectId(subject.getSubjectId());

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
		assertEquals("LECTURE", result.get(0).getSessionType());
	}

	@Test
	void findBySubjectId_shouldReturnEmptyList_whenSubjectDoesNotExist() {

		List<ClassSession> result = classSessionRepository.findBySubjectId(999); // ID, якого точно немає

		assertTrue(result.isEmpty());
	}

	@Test
	void findByTeacherId_shouldReturnClassSessions_whenTeacherIdExists() {

		List<ClassSession> result = classSessionRepository.findByTeacherId(teacher.getId());

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
	}

	@Test
	void findByTeacherId_shouldReturnEmptyList_whenTeacherIdDoesNotExist() {

		List<ClassSession> result = classSessionRepository.findByTeacherId(999L);

		assertTrue(result.isEmpty());
	}

	@Test
	void findByGroupId_shouldReturnClassSessions_whenGroupIdExists() {

		List<ClassSession> result = classSessionRepository.findByGroupId(group.getGroupId());

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
	}

	@Test
	void findByTeacherAndDayOfWeek_shouldReturnClassSessions_whenTeacherAndDayExist() {
		List<ClassSession> result = classSessionRepository.findByTeacherAndDayOfWeek(teacher.getId(),
				DayOfWeek.MONDAY.name());

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
		assertEquals(DayOfWeek.MONDAY.name(), result.get(0).getTimeSlot().getDayOfWeek());
	}

	@Test
	void findByTeacherAndDayOfWeek_shouldReturnEmptyList_whenTeacherExistsButDayDoesNot() {
		List<ClassSession> result = classSessionRepository.findByTeacherAndDayOfWeek(teacher.getId(),
				DayOfWeek.FRIDAY.name());

		assertTrue(result.isEmpty());
	}

	@Test
	void findByGroupAndDayOfWeek_shouldReturnClassSessions_whenGroupAndDayExist() {
		List<ClassSession> result = classSessionRepository.findByGroupAndDayOfWeek(group.getGroupId(),
				DayOfWeek.MONDAY.name());

		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
		assertEquals(DayOfWeek.MONDAY.name(), result.get(0).getTimeSlot().getDayOfWeek());
	}

	@Test
	void findByGroupAndDayOfWeek_shouldReturnEmptyList_whenGroupExistsButDayDoesNot() {
		List<ClassSession> result = classSessionRepository.findByGroupAndDayOfWeek(group.getGroupId(),
				DayOfWeek.FRIDAY.name());

		assertTrue(result.isEmpty());
	}

}
