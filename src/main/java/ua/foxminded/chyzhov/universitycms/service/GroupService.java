package ua.foxminded.chyzhov.universitycms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.repository.FacultyRepository;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;

@Service
@AllArgsConstructor
public class GroupService {

    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final GroupRepository groupRepository;

    private static final Logger logger = LoggerFactory.getLogger(GroupService.class);

    @Transactional
    public Group saveGroup(Group group, int facultyId, List<Long> studentIds, List<Integer> subjectIds) {

        if (groupRepository.existsByGroupName(group.getGroupName())) {
            logger.error("Group with name: {} already exists", group.getGroupName());
            throw new RuntimeException("Group with name " + group.getGroupName() + " already exists");
        }

        assignFaculty(group, facultyId);

        Group savedGroup = groupRepository.save(group);

        assignStudents(savedGroup, studentIds);
        assignSubjects(savedGroup, subjectIds);

        logger.info("Group with id: {} was successfully saved", savedGroup.getGroupId());

        return savedGroup;
    }

    public List<Group> getAllGroups() {

        List<Group> groups = groupRepository.findAll();

        logger.info("{} groups were found", groups.size());

        return groups;
    }

    public Optional<Group> getGroupById(int id) {

        Optional<Group> group = groupRepository.findById(id);

        if (group.isPresent()) {
            logger.info("Group with id: {} was successfully found", id);
        } else {
            logger.warn("Group with id: {} not found", id);
        }

        return group;
    }

    public Optional<Group> getGroupByName(String name) {

        Optional<Group> group = groupRepository.findByGroupName(name);

        if (group.isPresent()) {
            logger.info("Group with id: {} was successfully found by name: {}", group.get().getGroupId(), name);
        } else {
            logger.warn("Group with name: {} not found", name);
        }

        return group;
    }

    @Transactional
    public Group updateGroup(int id, Group groupDetails, int facultyId, List<Long> studentIds, List<Integer> subjectIds) {

        Optional<Group> optionalGroup = groupRepository.findById(id);

        if (optionalGroup.isEmpty()) {
            logger.error("Group with id: {} not found", id);
            throw new RuntimeException("Group with id: " + id + " not found");
        }

        Group group = optionalGroup.get();

        logger.info("Group with id: {} was successfully found to update", group.getGroupId());

        group.setGroupName(groupDetails.getGroupName());

        clearRelationships(group);

        assignRelationships(group, facultyId, studentIds, subjectIds);

        Group updatedGroup = groupRepository.save(group);

        logger.info("Group with id: {} was successfully updated", updatedGroup.getGroupId());

        return updatedGroup;
    }

    @Transactional
    public void deleteGroupById(int id) {
        if (!groupRepository.existsById(id)) {
            logger.error("Group with id: {} not found", id);
            throw new RuntimeException("Group with id: " + id + " not found");
        }

        clearRelationships(groupRepository.findById(id).get());

        groupRepository.deleteById(id);
        logger.info("Group with id: {} was successfully deleted", id);
    }

    private void assignRelationships(Group group, int facultyId, List<Long> studentIds, List<Integer> subjectIds) {

        assignFaculty(group, facultyId);
        assignStudents(group, studentIds);
        assignSubjects(group, subjectIds);
    }

    private void assignSubjects(Group group, List<Integer> subjectIds) {

        if (subjectIds != null && !subjectIds.isEmpty()) {

            List<Subject> subjects = subjectRepository.findAllById(subjectIds);

            group.setSubjects(subjects);

            for (Subject subject : subjects) {
                if (subject.getGroups() == null) {
                    subject.setGroups(new ArrayList<>());
                }
                if (!subject.getGroups().contains(group)) {
                    subject.getGroups().add(group);
                }
            }
            logger.info("Assigned {} subjects to group with id: {}", subjects.size(), group.getGroupId());
        }
    }

    private void assignStudents(Group group, List<Long> studentIds) {

        if (studentIds != null && !studentIds.isEmpty()) {

            List<Student> students = studentRepository.findAllById(studentIds);

            group.setStudents(students);

            for (Student student : students) {
                if (student.getGroup() == null || student.getGroup() != group) {
                    student.setGroup(group);
                }
            }
            logger.info("Assigned {} students to group with id: {}", students.size(), group.getGroupId());
        }
    }

    private void assignFaculty(Group group, int facultyId) {

        Optional<Faculty> facultyOptional = facultyRepository.findById(facultyId);

        if (facultyOptional.isPresent()) {

            Faculty faculty = facultyOptional.get();

            group.setFaculty(faculty);

            if (!faculty.getGroups().contains(group)) {
                faculty.getGroups().add(group);
            }
            logger.info("Assigned faculty with id: {} to group with id: {}", faculty.getFacultyId(), group.getGroupId());
        }
    }

    private void clearRelationships(Group group) {

        clearStudents(group);
        clearSubjects(group);
    }

    private void clearSubjects(Group group) {

        if (group.getSubjects() != null) {
            for (Subject subject : group.getSubjects()) {
                if (subject.getGroups() != null) {
                    subject.getGroups().remove(group);
                }
            }

            group.getSubjects().clear();
        }
    }

    private void clearStudents(Group group) {

        if (group.getStudents() != null) {
            for (Student student : group.getStudents()) {
                if (student.getGroup() != null) {
                    student.setGroup(null);
                }
            }

            group.getStudents().clear();
        }
    }

}
