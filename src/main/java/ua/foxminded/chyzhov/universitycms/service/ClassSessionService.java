package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.ClassSession;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;

@Service
@AllArgsConstructor
public class ClassSessionService {

	private ClassSessionRepository classSessionRepository;

	public ClassSession saveClassSession(ClassSession classSession) {
		return classSessionRepository.save(classSession);
	}

	public List<ClassSession> getAllClassSessions() {
		return classSessionRepository.findAll();
	}

	public Optional<ClassSession> getClassSessionById(int id) {
		return classSessionRepository.findById(id);
	}

	public List<ClassSession> getClassSessionsBySubjectId(int subjectId) {
		return classSessionRepository.findBySubjectId(subjectId);
	}

	public List<ClassSession> getClassSessionsByTeacherId(Long teacherId) {
		return classSessionRepository.findByTeacherId(teacherId);
	}

	public List<ClassSession> getClassSessionByGroupId(int groupId) {
		return classSessionRepository.findByGroupId(groupId);
	}

	public List<ClassSession> getClassSessionByRoomId(int roomId) {
		return classSessionRepository.findByRoomId(roomId);
	}

	public List<ClassSession> getClassSessionsByTimeSlotId(int timeSlotId) {
		return classSessionRepository.findByTimeSlotId(timeSlotId);
	}

	public List<ClassSession> getClassSessionsByTeacherAndDayOfWeek(Long teacherId, String dayOfWeek) {
		return classSessionRepository.findByTeacherAndDayOfWeek(teacherId, dayOfWeek);
	}

	public List<ClassSession> getClassSessionsByGroupAndDayOfWeek(int groupId, String dayOfWeek) {
		return classSessionRepository.findByGroupAndDayOfWeek(groupId, dayOfWeek);
	}

	public ClassSession updateClassSession(int classSessionId, ClassSession classSessionDetails) {
		ClassSession classSession = classSessionRepository.findById(classSessionId)
				.orElseThrow(() -> new RuntimeException("ClassSession with id: " + classSessionId + " not found"));

		classSession.setSessionType(classSessionDetails.getSessionType());
		classSession.setGroup(classSessionDetails.getGroup());
		classSession.setTeacher(classSessionDetails.getTeacher());
		classSession.setRoom(classSessionDetails.getRoom());
		classSession.setSubject(classSessionDetails.getSubject());
		classSession.setTimeSlot(classSessionDetails.getTimeSlot());

		return classSessionRepository.save(classSession);
	}

	public void deleteClassSessionById(int classSessionId) {
		if (!classSessionRepository.existsById(classSessionId)) {
			throw new RuntimeException("ClassSession with id: " + classSessionId + " not found");
		}

		classSessionRepository.deleteById(classSessionId);
	}

}
