package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;
import ua.foxminded.chyzhov.universitycms.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class StudentService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final SubjectRepository subjectRepository;
    private StudentRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Transactional
    public Student saveStudent(Student student, Long userId, Integer groupId, List<Integer> subjectIds) {

        assignUser(student, userId);

        Student savedStudent = studentRepository.save(student);

        assignRelationships(student, groupId, subjectIds);

        logger.info("Student with id: {} was successfully saved", savedStudent.getId());

        return savedStudent;
    }

    public List<Student> getAllStudents() {

        List<Student> students = studentRepository.findAll();

        logger.info("{} students were found", students.size());

        return students;
    }

    public Optional<Student> getStudentById(Long id) {

        Optional<Student> student = studentRepository.findById(id);

        if (student.isPresent()) {
            logger.info("Student with id: {} was successfully found", id);
        } else {
            logger.warn("Student with id: {} not found", id);
        }

        return student;
    }

    public List<Student> getStudentsByLastName(String lastName) {

        List<Student> students = studentRepository.findByLastName(lastName);

        logger.info("{} students were found by lastName: {}", students.size(), lastName);

        return students;
    }

    public List<Student> getStudentsByGroupId(int groupId) {

        List<Student> students = studentRepository.findByGroupId(groupId);

        logger.info("{} students were found by groupId: {}", students.size(), groupId);

        return students;
    }

    public List<Student> getStudentsByGradeYear(int gradeYear) {

        List<Student> students = studentRepository.findByGradeYear(gradeYear);

        logger.info("{} students were found by gradeYear: {}", students.size(), gradeYear);

        return students;
    }

    public List<Student> getStudentsBySubjectId(int subjectId) {

        List<Student> students = studentRepository.findBySubjectId(subjectId);

        logger.info("{} students were found by subjectId: {}", students.size(), subjectId);

        return students;
    }

    public int getStudentCountByGroupId(int groupId) {

        int count = studentRepository.countByGroupId(groupId);

        logger.info("{} students were counted by groupId: {}", count, groupId);

        return count;

    }

    @Transactional
    public Student updateStudent(Long id, Student studentDetails, Integer groupId, List<Integer> subjectIds) {
        Optional<Student> optionalStudent = studentRepository.findById(id);

        if (optionalStudent.isEmpty()) {
            logger.error("Student with id: {} not found", id);
            throw new RuntimeException("Student with id: " + id + " not found");
        }

        Student student = optionalStudent.get();

        logger.info("Student with id: {} was successfully found to update", student.getId());

        student.setGradeYear(studentDetails.getGradeYear());

        clearRelationships(student);

        assignRelationships(student, groupId, subjectIds);

        Student updatedStudent = studentRepository.save(student);

        logger.info("Student with id: {} was successfully updated", updatedStudent.getId());

        return updatedStudent;
    }

    private void assignRelationships(Student student, Integer groupId, List<Integer> subjectIds) {

        assignGroup(student, groupId);
        assignSubjects(student, subjectIds);
    }

    private void clearRelationships(Student student) {

        clearGroup(student);
        clearSubjects(student);
    }

    private void clearSubjects(Student student) {

        if (student.getSubjects() != null) {

            for (Subject subject : student.getSubjects()) {

                if (subject.getStudents().contains(student)) {

                    subject.getStudents().remove(student);
                }
            }

            student.getSubjects().clear();
        }
    }

    private void clearGroup(Student student) {

        if (student.getGroup() != null) {

            Group group = student.getGroup();

            group.getStudents().remove(student);

            student.setGroup(null);
        }
    }

    @Transactional
    public void deleteStudentById(Long id) {
        if (!studentRepository.existsById(id)) {
            logger.error("Student with id: {} not found", id);
            throw new RuntimeException("Student with id: " + id + " not found");
        }

        clearRelationships(studentRepository.findById(id).get());

        studentRepository.deleteById(id);

        logger.info("Student with id: {} was successfully deleted", id);
    }

    private void assignSubjects(Student student, List<Integer> subjectIds) {

        if (subjectIds != null && !subjectIds.isEmpty()) {

            List<Subject> subjects = subjectRepository.findAllById(subjectIds);

            student.setSubjects(subjects);

            for (Subject subject : subjects) {

                if (subject.getStudents() == null) {
                    subject.setStudents(new ArrayList<>());
                }

                if (!subject.getStudents().contains(student)) {
                    subject.getStudents().add(student);
                }
            }
            logger.info("Assigned {} subjects to student with id: {}", subjects.size(), student.getId());
        }
    }

    private void assignGroup(Student student, Integer groupId) {

        Optional<Group> groupOptional = groupRepository.findById(groupId);

        if (groupOptional.isPresent()) {

            Group group = groupOptional.get();

            student.setGroup(group);

            if (!group.getStudents().contains(student)) {
                group.getStudents().add(student);
            }

            logger.info("Assigned group with id: {} to student with id: {}", group.getGroupId(), student.getId());
        }
    }

    private void assignUser(Student student, Long userId) {

        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent()) {

            User user = userOptional.get();

            student.setUser(user);

            logger.info("Assigned user with id: {} to student with id: {}", user.getId(), student.getId());
        }

    }

}
