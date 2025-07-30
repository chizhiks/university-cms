package ua.foxminded.chyzhov.universitycms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.*;
import ua.foxminded.chyzhov.universitycms.repository.DepartmentRepository;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;
import ua.foxminded.chyzhov.universitycms.repository.UserRepository;

@Service
@AllArgsConstructor
public class TeacherService {

    private final DepartmentRepository departmentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final RoleManagementService roleManagementService;

    private static final Logger logger = LoggerFactory.getLogger(TeacherService.class);

    @Transactional
    public Teacher saveTeacher(Teacher teacher, Long userId, Integer departmentId, List<Integer> subjectIds) {

        assignUser(teacher, userId);

        Teacher savedTeacher = teacherRepository.save(teacher);

        roleManagementService.updateUserRole(userId, Role.TEACHER);

        assignRelationships(teacher, departmentId, subjectIds);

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
            logger.warn("Teacher with id: {} not found", id);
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

    @Transactional
    public Teacher updateTeacher(Long id, Teacher teacherDetails, Integer departmentId, List<Integer> subjectIds) {

        Optional<Teacher> optionalTeacher = teacherRepository.findById(id);

        if (optionalTeacher.isEmpty()) {
            logger.error("Teacher with id: {} not found", id);
            throw new RuntimeException("Teacher with id: " + id + " not found");
        }

        Teacher teacher = optionalTeacher.get();

        logger.info("Teacher with id: {} was successfully found to update", teacher.getId());

        teacher.setPosition(teacherDetails.getPosition());

        clearRelationships(teacher);

        assignRelationships(teacher, departmentId, subjectIds);

        Teacher updatedTeacher = teacherRepository.save(teacher);

        logger.info("Teacher with id: {} was successfully updated", updatedTeacher.getId());

        return updatedTeacher;
    }

    @Transactional
    public void deleteTeacherById(Long id) {
        if (!teacherRepository.existsById(id)) {
            logger.error("Teacher with id: {} not found", id);
            throw new RuntimeException("Teacher with id: " + id + " not found");
        }

        clearRelationships(teacherRepository.findById(id).get());

        teacherRepository.deleteById(id);

        logger.info("Teacher with id: {} was successfully deleted", id);
    }

    private void assignSubjects(Teacher teacher, List<Integer> subjectIds) {

        if (subjectIds != null && !subjectIds.isEmpty()) {

            List<Subject> subjects = subjectRepository.findAllById(subjectIds);

            teacher.setSubjects(subjects);

            for (Subject subject : subjects) {

                if (subject.getTeachers() == null) {
                    subject.setTeachers(new ArrayList<>());
                }

                if (!subject.getTeachers().contains(teacher)) {
                    subject.getTeachers().add(teacher);
                }
            }
            logger.info("Assigned {} subjects to teacher with id: {}", subjects.size(), teacher.getId());
        }
    }

    private void assignDepartment(Teacher teacher, Integer departmentId) {

        Optional<Department> departmentOptional = departmentRepository.findById(departmentId);

        if (departmentOptional.isPresent()) {

            Department department = departmentOptional.get();

            teacher.setDepartment(department);

            if (!department.getTeachers().contains(teacher)) {
                department.getTeachers().add(teacher);
            }

            logger.info("Assigned department with id: {} to teacher with id: {}", department.getDepartmentId(), teacher.getId());
        }
    }

    private void assignRelationships(Teacher teacher, Integer departmentId, List<Integer> subjectIds) {

        assignDepartment(teacher, departmentId);
        assignSubjects(teacher, subjectIds);
    }

    private void assignUser(Teacher teacher, Long userId) {

        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent()) {

            User user = userOptional.get();

            teacher.setUser(user);

            logger.info("Assigned user with id: {} to teacher with id: {}", user.getId(), teacher.getId());
        }
    }

    private void clearRelationships(Teacher teacher) {

        clearDepartment(teacher);
        clearSubjects(teacher);
        clearClassSessions(teacher);
    }

    private void clearClassSessions(Teacher teacher) {

        if (teacher.getClassSessions() != null) {

            for (ClassSession classSession : teacher.getClassSessions()) {

                if (classSession.getTeacher().equals(teacher)) {

                    classSession.setTeacher(null);
                }
            }

            teacher.getClassSessions().clear();
        }
    }

    private void clearDepartment(Teacher teacher) {

        if (teacher.getDepartment() != null) {

            Department department = teacher.getDepartment();

            department.getTeachers().remove(teacher);

            teacher.setDepartment(null);
        }
    }

    private void clearSubjects(Teacher teacher) {

        if (teacher.getSubjects() != null) {

            for (Subject subject : teacher.getSubjects()) {

                if (subject.getTeachers().contains(teacher)) {

                    subject.getTeachers().remove(teacher);
                }
            }

            teacher.getSubjects().clear();
        }
    }

}
