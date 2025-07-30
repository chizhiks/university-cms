package ua.foxminded.chyzhov.universitycms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;

@Service
@AllArgsConstructor
public class SubjectService {

    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    private static final Logger logger = LoggerFactory.getLogger(SubjectService.class);

    @Transactional
    public Subject saveSubject(Subject subject, List<Integer> groupIds, List<Long> teacherIds, List<Long> studentIds) {

        if (subjectRepository.existsBySubjectName(subject.getSubjectName())) {
            logger.error("Subject with name: {} already exists", subject.getSubjectName());
            throw new RuntimeException("Subject with name " + subject.getSubjectName() + " already exists");
        }

        Subject savedSubject = subjectRepository.save(subject);

        assignRelationships(savedSubject, groupIds, teacherIds, studentIds);

        logger.info("Subject with id: {} was successfully saved", savedSubject.getSubjectId());

        return savedSubject;
    }

    public List<Subject> getAllSubjects() {

        List<Subject> subjects = subjectRepository.findAll();

        logger.info("{} subjects were found", subjects.size());

        return subjects;
    }

    public Optional<Subject> getSubjectById(int subjectId) {

        Optional<Subject> subject = subjectRepository.findById(subjectId);

        if (subject.isPresent()) {
            logger.info("Subject with id: {} was successfully found", subjectId);
        } else {
            logger.warn("Subject with id: {} not found", subjectId);
        }

        return subject;
    }

    public Optional<Subject> getSubjectByName(String subjectName) {

        Optional<Subject> subject = subjectRepository.findBySubjectName(subjectName);

        if (subject.isPresent()) {
            logger.info("Subject with id: {} was successfully found by subjectName: {}", subject.get().getSubjectId(),
                    subjectName);
        } else {
            logger.warn("Subject with subjectName: {} not found", subjectName);
        }

        return subject;
    }

    public List<Subject> getSubjectsByCredits(int credits) {

        List<Subject> subjects = subjectRepository.findByCredits(credits);

        logger.info("{} subjects were found by credits: {}", subjects.size(), credits);

        return subjects;
    }

    public List<Subject> getSubjectByGroupId(int groupId) {

        List<Subject> subjects = subjectRepository.findByGroupId(groupId);

        logger.info("{} subjects were found by groupId: {}", subjects.size(), groupId);

        return subjects;
    }

    public List<Subject> getSubjectsByTeacherId(Long teacherId) {

        List<Subject> subjects = subjectRepository.findByTeacherId(teacherId);

        logger.info("{} subjects were found by teacherId: {}", subjects.size(), teacherId);

        return subjects;
    }

    @Transactional
    public Subject updateSubject(int id, Subject subjectDetails, List<Integer> groupIds, List<Long> teacherIds, List<Long> studentIds) {

        Optional<Subject> optionalSubject = subjectRepository.findById(id);

        if (optionalSubject.isEmpty()) {
            logger.error("Subject with id: {} not found", id);
            throw new RuntimeException("Subject with id: " + id + " not found");
        }

        Subject subject = optionalSubject.get();

        logger.info("Subject with id: {} was successfully found to update", subject.getSubjectId());

        subject.setSubjectName(subjectDetails.getSubjectName());
        subject.setCredits(subjectDetails.getCredits());

        clearRelationships(subject);

        assignRelationships(subject, groupIds, teacherIds, studentIds);

        Subject updatedSubject = subjectRepository.save(subject);

        logger.info("Subject with id: {} was successfully updated", updatedSubject.getSubjectId());

        return updatedSubject;
    }

    @Transactional
    public void deleteSubjectById(int id) {
        if (!subjectRepository.existsById(id)) {
            logger.error("Subject with id: {} not found", id);
            throw new RuntimeException("Subject with id: " + id + " not found");
        }

        subjectRepository.deleteById(id);

        logger.info("Subject with id: {} was successfully deleted", id);
    }

    private void assignRelationships(Subject subject, List<Integer> groupIds, List<Long> teacherIds, List<Long> studentIds) {

        assignGroups(subject, groupIds);
        assignTeachers(subject, teacherIds);
        assignStudents(subject, studentIds);
    }

    private void assignStudents(Subject subject, List<Long> studentIds) {

        if (studentIds != null && !studentIds.isEmpty()) {

            List<Student> students = studentRepository.findAllById(studentIds);

            subject.setStudents(students);

            for (Student student : students) {
                if (student.getSubjects() == null) {
                    student.setSubjects(new ArrayList<>());
                }
                if (!student.getSubjects().contains(subject)) {
                    student.getSubjects().add(subject);
                }
            }
            logger.info("Assigned {} students to subject with id: {}", students.size(), subject.getSubjectId());
        }
    }

    private void assignTeachers(Subject subject, List<Long> teacherIds) {

        if (teacherIds != null && !teacherIds.isEmpty()) {

            List<Teacher> teachers = teacherRepository.findAllById(teacherIds);

            subject.setTeachers(teachers);

            for (Teacher teacher : teachers) {
                if (teacher.getSubjects() == null) {
                    teacher.setSubjects(new ArrayList<>());
                }
                if (!teacher.getSubjects().contains(subject)) {
                    teacher.getSubjects().add(subject);
                }
            }
            logger.info("Assigned {} teachers to subject with id: {}", teachers.size(), subject.getSubjectId());
        }
    }

    private void assignGroups(Subject subject, List<Integer> groupIds) {

        if (groupIds != null && !groupIds.isEmpty()) {

            List<Group> groups = groupRepository.findAllById(groupIds);

            subject.setGroups(groups);

            for (Group group : groups) {
                if (group.getSubjects() == null) {
                    group.setSubjects(new ArrayList<>());
                }
                if (!group.getSubjects().contains(subject)) {
                    group.getSubjects().add(subject);
                }
            }
            logger.info("Assigned {} groups to subject with id: {}", groups.size(), subject.getSubjectId());
        }
    }

    private void clearRelationships(Subject subject) {

        clearGroups(subject);
        clearTeachers(subject);
        clearStudents(subject);
    }

    private void clearStudents(Subject subject) {

        if (subject.getStudents() != null) {
            for (Student student : subject.getStudents()) {
                if (student.getSubjects() != null) {
                    student.getSubjects().remove(subject);
                }
            }
            subject.getStudents().clear();
        }
    }

    private void clearTeachers(Subject subject) {

        if (subject.getTeachers() != null) {
            for (Teacher teacher : subject.getTeachers()) {
                if (teacher.getSubjects() != null) {
                    teacher.getSubjects().remove(subject);
                }
            }
            subject.getTeachers().clear();
        }
    }

    private void clearGroups(Subject subject) {

        if (subject.getGroups() != null) {
            for (Group group : subject.getGroups()) {
                if (group.getSubjects() != null) {
                    group.getSubjects().remove(subject);
                }
            }
            subject.getGroups().clear();
        }
    }

}
