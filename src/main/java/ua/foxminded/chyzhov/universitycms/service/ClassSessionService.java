package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.ClassSession;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;

@Service
@AllArgsConstructor
public class ClassSessionService {

    private final ClassSessionRepository classSessionRepository;

    private static final Logger logger = LoggerFactory.getLogger(ClassSessionService.class);

    @Transactional(readOnly = true)
    public ClassSession saveClassSession(ClassSession classSession) {

        ClassSession savedSession = classSessionRepository.save(classSession);

        logger.info("Class session with id: {} was successfully saved", savedSession.getSessionId());

        return savedSession;
    }

    public List<ClassSession> getAllClassSessions() {

        List<ClassSession> classSessions = classSessionRepository.findAll();

        logger.info("{} class sessions were successfully found", classSessions.size());

        return classSessions;
    }

    public Optional<ClassSession> getClassSessionById(int id) {

        Optional<ClassSession> classSession = classSessionRepository.findById(id);

        if (classSession.isPresent()) {
            logger.info("Class session with id: {} was successfully found", id);
        } else {
            logger.warn("No class session with id: {} was found", id);
        }

        return classSession;
    }

    public List<ClassSession> getClassSessionsBySubjectId(int subjectId) {

        List<ClassSession> classSessions = classSessionRepository.findBySubjectId(subjectId);

        logger.info("{} class sessions were successfully found by subjectId: {}", classSessions, subjectId);

        return classSessions;
    }

    public List<ClassSession> getClassSessionsByTeacherId(Long teacherId) {

        List<ClassSession> classSessions = classSessionRepository.findByTeacherId(teacherId);

        logger.info("{} class sessions were successfully found by teacherId: {}", classSessions, teacherId);

        return classSessions;
    }

    public List<ClassSession> getClassSessionByGroupId(int groupId) {

        List<ClassSession> classSessions = classSessionRepository.findByGroupId(groupId);

        logger.info("{} class sessions were successfully found by groupId: {}", classSessions, groupId);

        return classSessions;
    }

    public List<ClassSession> getClassSessionByRoomId(int roomId) {

        List<ClassSession> classSessions = classSessionRepository.findByRoomId(roomId);

        logger.info("{} class sessions were successfully found by roomId: {}", classSessions, roomId);

        return classSessions;
    }

    public List<ClassSession> getClassSessionsByTimeSlotId(int timeSlotId) {

        List<ClassSession> classSessions = classSessionRepository.findByTimeSlotId(timeSlotId);

        logger.info("{} class sessions were successfully found by timeSlotId: {}", classSessions, timeSlotId);

        return classSessions;
    }

    public List<ClassSession> getClassSessionsByTeacherAndDayOfWeek(Long teacherId, String dayOfWeek) {

        List<ClassSession> classSessions = classSessionRepository.findByTeacherAndDayOfWeek(teacherId, dayOfWeek);

        logger.info("{} class sessions were successfully found by teacherId: {} and dayOfWeek: {}", classSessions,
                teacherId, dayOfWeek);

        return classSessions;
    }

    public List<ClassSession> getClassSessionsByGroupAndDayOfWeek(int groupId, String dayOfWeek) {

        List<ClassSession> classSessions = classSessionRepository.findByGroupAndDayOfWeek(groupId, dayOfWeek);

        logger.info("{} class sessions were successfully found by groupId: {} and dayOfWeek: {}", classSessions,
                groupId, dayOfWeek);

        return classSessions;
    }

    @Transactional(readOnly = true)
    public ClassSession updateClassSession(int classSessionId, ClassSession classSessionDetails) {

        Optional<ClassSession> optionalSession = classSessionRepository.findById(classSessionId);

        if (optionalSession.isEmpty()) {
            logger.error("ClassSession with id: {} not found", classSessionId);
            throw new RuntimeException("ClassSession with id: " + classSessionId + " not found");
        }

        ClassSession classSession = optionalSession.get();

        logger.info("Class session with id: {} was successfully found to update", classSession.getSessionId());

        classSession.setSessionType(classSessionDetails.getSessionType());
        classSession.setGroup(classSessionDetails.getGroup());
        classSession.setTeacher(classSessionDetails.getTeacher());
        classSession.setRoom(classSessionDetails.getRoom());
        classSession.setSubject(classSessionDetails.getSubject());
        classSession.setTimeSlot(classSessionDetails.getTimeSlot());

        ClassSession updatedSession = classSessionRepository.save(classSession);

        logger.info("Class session with id: {} was successfully updated", classSession.getSessionId());

        return updatedSession;
    }

    @Transactional(readOnly = true)
    public void deleteClassSessionById(int classSessionId) {

        if (!classSessionRepository.existsById(classSessionId)) {
            logger.error("ClassSession with id: {} not found", classSessionId);
            throw new RuntimeException("ClassSession with id: " + classSessionId + " not found");
        }

        classSessionRepository.deleteById(classSessionId);

        logger.info("Class session with id: {} was successfully deleted", classSessionId);
    }

}
