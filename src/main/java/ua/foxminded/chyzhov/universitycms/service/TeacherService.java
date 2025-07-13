package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;

@Service
@AllArgsConstructor
public class TeacherService {

    private TeacherRepository teacherRepository;

    private static final Logger logger = LoggerFactory.getLogger(TeacherService.class);

    @Transactional(readOnly = true)
    public Teacher saveTeacher(Teacher teacher) {

        Teacher savedTeacher = teacherRepository.save(teacher);

        logger.info("Teacher with id: {} was successfully saved", savedTeacher.getId());

        return savedTeacher;
    }

    public List<Teacher> getAllTeachers() {

        List<Teacher> teachers = teacherRepository.findAll();

        logger.info("{} teachers were found", teachers.size());

        return teachers;
    }

    public Optional<Teacher> getTeacherById(Long id) {

        Optional<Teacher> teacher = teacherRepository.findById(id);

        if (teacher.isPresent()) {
            logger.info("Teacher with id: {} was successfully found", id);
        } else {
            logger.warn("Teacher with id: {] not found", id);
        }

        return teacher;
    }

    public List<Teacher> getTeachersByLastName(String lastName) {

        List<Teacher> teachers = teacherRepository.findByLastName(lastName);

        logger.info("{} teachers were found by lastName: {}", teachers.size(), lastName);

        return teachers;
    }

    public List<Teacher> getTeachersByDepartmentId(int departmentId) {

        List<Teacher> teachers = teacherRepository.findByDepartmentId(departmentId);

        logger.info("{} teachers were found by departmentId: {}", teachers.size(), departmentId);

        return teachers;
    }

    public List<Teacher> getTeachersByPosition(String position) {

        List<Teacher> teachers = teacherRepository.findByPosition(position);

        logger.info("{} teachers were found by position: {}", teachers.size(), position);

        return teachers;
    }

    public List<Teacher> getTeachersBySubjectId(int subjectId) {

        List<Teacher> teachers = teacherRepository.findBySubjectId(subjectId);

        logger.info("{} teachers were found by subjectId: {}", teachers.size(), subjectId);

        return teachers;
    }

    @Transactional(readOnly = true)
    public Teacher updateTeacher(Long id, Teacher teacherDetails) {

        Optional<Teacher> optionalTeacher = teacherRepository.findById(id);

        if (optionalTeacher.isEmpty()) {
            logger.error("Teacher with id: {} not found", id);
            throw new RuntimeException("Teacher with id: " + id + " not found");
        }

        Teacher teacher = optionalTeacher.get();

        logger.info("Teacher with id: {} was successfully found to update", teacher.getId());

        teacher.setPosition(teacherDetails.getPosition());
        teacher.setDepartment(teacherDetails.getDepartment());
        teacher.setSubjects(teacherDetails.getSubjects());

        Teacher updatedTeacher = teacherRepository.save(teacher);

        logger.info("Teacher with id: {} was successfully updated", updatedTeacher.getId());

        return updatedTeacher;
    }

    @Transactional(readOnly = true)
    public void deleteTeacherById(Long id) {
        if (!teacherRepository.existsById(id)) {
            logger.error("Teacher with id: {} not found", id);
            throw new RuntimeException("Teacher with id: " + id + " not found");
        }

        teacherRepository.deleteById(id);

        logger.info("Teacher with id: {} was successfully deleted", id);
    }

}
