package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.*;
import ua.foxminded.chyzhov.universitycms.repository.*;

@Service
@AllArgsConstructor
public class ClassSessionService {

    private final ClassSessionRepository classSessionRepository;

    private static final Logger logger = LoggerFactory.getLogger(ClassSessionService.class);
    private final RoomRepository roomRepository;
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;

    @Transactional
    public ClassSession saveClassSession(ClassSession classSession, int subjectId, Long teacherId, int groupId, int roomId) {

        if (!classSession.isRecurring()) {
            classSession.setRecurrenceType(null);
            classSession.setRecurrenceInterval(0);
            classSession.setEndDate(null);
        }

        assignRelationships(classSession, subjectId, teacherId, groupId, roomId);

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

    @Transactional
    public ClassSession updateClassSession(int classSessionId, ClassSession classSessionDetails, int subjectId, Long teacherId, int groupId, int roomId) {

        Optional<ClassSession> optionalSession = classSessionRepository.findById(classSessionId);

        if (optionalSession.isEmpty()) {
            logger.error("ClassSession with id: {} not found", classSessionId);
            throw new RuntimeException("ClassSession with id: " + classSessionId + " not found");
        }

        ClassSession classSession = optionalSession.get();

        logger.info("Class session with id: {} was successfully found to update", classSession.getSessionId());

        classSession.setSessionType(classSessionDetails.getSessionType());
        classSession.setStartTime(classSessionDetails.getStartTime());
        classSession.setEndTime(classSessionDetails.getEndTime());
        classSession.setDate(classSessionDetails.getDate());
        classSession.setRecurring(classSessionDetails.isRecurring());

        if (!classSessionDetails.isRecurring()) {
            classSession.setRecurrenceType(null);
            classSession.setRecurrenceInterval(0);
            classSession.setEndDate(null);
            logger.info("Cleared recurrence fields for non-recurring session with id: {}", classSessionId);
        } else {
            classSession.setRecurrenceType(classSessionDetails.getRecurrenceType());
            classSession.setRecurrenceInterval(classSessionDetails.getRecurrenceInterval());
            classSession.setEndDate(classSessionDetails.getEndDate());
        }

        assignRelationships(classSession, subjectId, teacherId, groupId, roomId);

        ClassSession updatedSession = classSessionRepository.save(classSession);

        logger.info("Class session with id: {} was successfully updated", classSession.getSessionId());

        return updatedSession;
    }

    @Transactional
    public void deleteClassSessionById(int classSessionId) {
        Optional<ClassSession> classSessionOptional = classSessionRepository.findById(classSessionId);

        if (classSessionOptional.isEmpty()) {
            logger.error("ClassSession with id: {} not found", classSessionId);
            throw new RuntimeException("ClassSession with id: " + classSessionId + " not found");
        }

        ClassSession classSession = classSessionOptional.get();

        clearRelationships(classSession);

        classSessionRepository.deleteById(classSessionId);
        classSessionRepository.flush();

        logger.info("Class session with id: {} was successfully deleted", classSessionId);
    }

    private void clearRelationships(ClassSession classSession) {

        if (classSession.getSubject() != null) {
            classSession.getSubject().getClassSessions().remove(classSession);
        }
        if (classSession.getTeacher() != null) {
            classSession.getTeacher().getClassSessions().remove(classSession);
        }
        if (classSession.getGroup() != null) {
            classSession.getGroup().getClassSessions().remove(classSession);
        }
        if (classSession.getRoom() != null) {
            classSession.getRoom().getClassSessions().remove(classSession);
        }
    }

    private void assignRelationships(ClassSession classSession, int subjectId, Long teacherId, int groupId, int roomId) {

        assignSubject(classSession, subjectId);
        assignTeacher(classSession, teacherId);
        assignGroup(classSession, groupId);
        assignRoom(classSession, roomId);
    }

    private void assignSubject(ClassSession classSession, int subjectId) {

        Optional<Subject> subjectOptional = subjectRepository.findById(subjectId);

        if (subjectOptional.isPresent()) {

            Subject subject = subjectOptional.get();

            classSession.setSubject(subject);

            if (!subject.getClassSessions().contains(classSession)) {
                subject.getClassSessions().add(classSession);
            }
            logger.info("Assigned subject with id: {} to classSession with id: {}", subject.getSubjectId(), classSession.getSessionId());
        }
    }

    private void assignTeacher(ClassSession classSession, Long teacherId) {

        Optional<Teacher> teacherOptional = teacherRepository.findById(teacherId);

        if (teacherOptional.isPresent()) {

            Teacher teacher = teacherOptional.get();

            classSession.setTeacher(teacher);

            if (!teacher.getClassSessions().contains(classSession)) {
                teacher.getClassSessions().add(classSession);
            }
            logger.info("Assigned teacher with id: {} to classSession with id: {}", teacher.getId(), classSession.getSessionId());
        }
    }

    private void assignGroup(ClassSession classSession, int groupId) {

        Optional<Group> groupOptional = groupRepository.findById(groupId);

        if (groupOptional.isPresent()) {

            Group group = groupOptional.get();

            classSession.setGroup(group);

            if (!group.getClassSessions().contains(classSession)) {
                group.getClassSessions().add(classSession);
            }
            logger.info("Assigned group with id: {} to classSession with id: {}", group.getGroupId(), classSession.getSessionId());
        }
    }

    private void assignRoom(ClassSession classSession, int roomId) {

        Optional<Room> roomOptional = roomRepository.findById(roomId);

        if (roomOptional.isPresent()) {

            Room room = roomOptional.get();

            classSession.setRoom(room);

            if (!room.getClassSessions().contains(classSession)) {
                room.getClassSessions().add(classSession);
            }
            logger.info("Assigned room with id: {} to classSession with id: {}", room.getRoomId(), classSession.getSessionId());
        }
    }

}
