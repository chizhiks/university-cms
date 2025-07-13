package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;

@Service
@AllArgsConstructor
public class StudentService {

    private StudentRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Transactional(readOnly = true)
    public Student saveStudent(Student student) {

        Student savedStudent = studentRepository.save(student);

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
            logger.warn("Student with id: {] not found", id);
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

    @Transactional(readOnly = true)
    public Student updateStudent(Long id, Student studentDetails) {
        Optional<Student> optionalStudent = studentRepository.findById(id);

        if (optionalStudent.isEmpty()) {
            logger.error("Student with id: {} not found", id);
            throw new RuntimeException("Student with id: " + id + " not found");
        }

        Student student = optionalStudent.get();

        logger.info("Student with id: {} was successfully found to update", student.getId());

        student.setGradeYear(studentDetails.getGradeYear());
        student.setGroup(studentDetails.getGroup());
        student.setSubjects(studentDetails.getSubjects());

        Student updatedStudent = studentRepository.save(student);

        logger.info("Student with id: {} was successfully updated", updatedStudent.getId());

        return updatedStudent;
    }

    @Transactional(readOnly = true)
    public void deleteStudentById(Long id) {
        if (!studentRepository.existsById(id)) {
            logger.error("Student with id: {} not found", id);
            throw new RuntimeException("Student with id: " + id + " not found");
        }

        studentRepository.deleteById(id);

        logger.info("Student with id: {} was successfully deleted", id);
    }

}
