package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Role;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;
import ua.foxminded.chyzhov.universitycms.repository.UserRepository;

@Service
@AllArgsConstructor
public class RoleManagementService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    private static final Logger logger = LoggerFactory.getLogger(RoleManagementService.class);

    @Transactional
    public void updateUserRole(Long userId, Role role) {

        userRepository.findById(userId).ifPresent(user -> {
            user.setRole(role);
            userRepository.save(user);
            logger.info("Updated user role to {} for user with id: {}", role, userId);
        });
    }

    @Transactional
    public String handleRoleUpdate(User user, Role oldRole, Role newRole) {

        deleteOldRoleEntity(user, oldRole);

        return getRedirectUrlForNewRole(user, newRole);
    }

    private void deleteOldRoleEntity(User user, Role oldRole) {

        switch (oldRole) {
            case STUDENT:
                studentRepository.findById(user.getId()).ifPresent(student -> {
                    clearStudentRelationships(student);
                    studentRepository.deleteById(user.getId());
                    logger.info("Deleted student entity for user with id: {}", user.getId());
                });
                break;
            case TEACHER:
                teacherRepository.findById(user.getId()).ifPresent(teacher -> {
                    clearTeacherRelationships(teacher);
                    teacherRepository.deleteById(user.getId());
                    logger.info("Deleted teacher entity for user with id: {}", user.getId());
                });
                break;
            case ADMIN:
                // There is no Admin entity so do nothing
                break;
        }
    }

    private String getRedirectUrlForNewRole(User user, Role newRole) {

        switch (newRole) {
            case STUDENT:
                return "/api/students/new?userId=" + user.getId();
            case TEACHER:
                return "/api/teachers/new?userId=" + user.getId();
            case ADMIN:
                return "/api/users/" + user.getId();
            default:
                return "/api/users/" + user.getId();
        }
    }

    private void clearStudentRelationships(ua.foxminded.chyzhov.universitycms.entity.Student student) {

        if (student.getGroup() != null) {

            student.getGroup().getStudents().remove(student);
            student.setGroup(null);
        }

        if (student.getSubjects() != null) {

            student.getSubjects().forEach(subject ->
                    subject.getStudents().remove(student));
            student.getSubjects().clear();
        }
    }

    private void clearTeacherRelationships(ua.foxminded.chyzhov.universitycms.entity.Teacher teacher) {

        if (teacher.getDepartment() != null) {

            teacher.getDepartment().getTeachers().remove(teacher);
            teacher.setDepartment(null);
        }

        if (teacher.getSubjects() != null) {

            teacher.getSubjects().forEach(subject ->
                    subject.getTeachers().remove(teacher));
            teacher.getSubjects().clear();
        }

        if (teacher.getClassSessions() != null) {

            teacher.getClassSessions().forEach(session ->
                    session.setTeacher(null));
            teacher.getClassSessions().clear();
        }
    }
}