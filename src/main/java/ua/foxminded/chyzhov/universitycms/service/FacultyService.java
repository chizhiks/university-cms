package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.repository.DepartmentRepository;
import ua.foxminded.chyzhov.universitycms.repository.FacultyRepository;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;

@Service
@AllArgsConstructor
public class FacultyService {

    private final FacultyRepository facultyRepository;

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);
    private final GroupRepository groupRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public Faculty saveFaculty(Faculty faculty, List<Integer> departmentIds, List<Integer> groupIds) {

        if (facultyRepository.existsByFacultyName(faculty.getFacultyName())) {
            logger.error("Faculty with name: " + faculty.getFacultyName() + " already exists");
            throw new RuntimeException("Faculty with name: " + faculty.getFacultyName() + " already exists");
        }

        Faculty savedFaculty = facultyRepository.save(faculty);

        assignRelationships(savedFaculty, departmentIds, groupIds);

        logger.info("Faculty with id: {} was successfully saved", savedFaculty.getFacultyId());

        return savedFaculty;
    }

    private void assignRelationships(Faculty faculty, List<Integer> departmentIds, List<Integer> groupIds) {

        assignDepartments(faculty, departmentIds);
        assignGroups(faculty, groupIds);
    }

    private void assignDepartments(Faculty faculty, List<Integer> departmentIds) {

        if (departmentIds != null && !departmentIds.isEmpty()) {

            List<Department> departments = departmentRepository.findAllById(departmentIds);

            faculty.setDepartments(departments);

            for (Department department : departments) {
                if (department.getFaculty() == null || department.getFaculty() != faculty) {
                    department.setFaculty(faculty);
                }
            }
            logger.info("Assigned {} departments to faculty with id: {}", departments.size(), faculty.getFacultyId());
        }
    }

    private void assignGroups(Faculty faculty, List<Integer> groupIds) {

        if (groupIds != null && !groupIds.isEmpty()) {

            List<Group> groups = groupRepository.findAllById(groupIds);

            faculty.setGroups(groups);

            for (Group group : groups) {
                if (group.getFaculty() == null || group.getFaculty() != faculty) {
                    group.setFaculty(faculty);
                }
            }
            logger.info("Assigned {} groups to faculty with id: {}", groups.size(), faculty.getFacultyId());
        }
    }

    private void clearRelationships(Faculty faculty) {

        clearDepartments(faculty);
        clearGroups(faculty);
    }

    private void clearDepartments(Faculty faculty) {

        if (faculty.getDepartments() != null && !faculty.getDepartments().isEmpty()) {
            for (Department department : faculty.getDepartments()) {
                department.setFaculty(null);
            }

            faculty.getDepartments().clear();
        }
    }

    private void clearGroups (Faculty faculty) {

        if (faculty.getGroups() != null && !faculty.getGroups().isEmpty()) {
            for (Group group : faculty.getGroups()) {
                group.setFaculty(null);
            }

            faculty.getGroups().clear();
        }
    }

    public List<Faculty> getAllFaculties() {

        List<Faculty> faculties = facultyRepository.findAll();

        logger.info("{} faculties were successfully found", faculties.size());

        return faculties;
    }

    public Optional<Faculty> getFacultyById(int id) {

        Optional<Faculty> faculty = facultyRepository.findById(id);

        if (faculty.isPresent()) {
            logger.info("Faculty with id: {} was successfully found", id);
        } else {
            logger.warn("Faculty witn id: {} not found", id);
        }

        return faculty;
    }

    public Optional<Faculty> getFacultyByName(String name) {

        Optional<Faculty> faculty = facultyRepository.findByFacultyName(name);

        if (faculty.isPresent()) {
            logger.info("Faculty with id: {} was successfully found by name: {}", faculty.get().getFacultyId(), name);
        } else {
            logger.warn("Faculty witn name: {} not found", name);
        }

        return faculty;
    }

    @Transactional
    public Faculty updateFaculty(int id, Faculty facultyDetails, List<Integer> departmentIds, List<Integer> groupIds) {

        Optional<Faculty> optionalFaculty = facultyRepository.findById(id);

        if (optionalFaculty.isEmpty()) {
            logger.error("Faculty with id: {} not found", id);
            throw new RuntimeException("Faculty with id: " + id + " not found");
        }

        Faculty faculty = optionalFaculty.get();

        logger.info("Faculty with id: {} was successfully found to update", faculty.getFacultyId());

        faculty.setFacultyName(facultyDetails.getFacultyName());

        clearRelationships(faculty);
        assignRelationships(faculty, departmentIds, groupIds);

        Faculty updatedFaculty = facultyRepository.save(faculty);

        logger.info("Faculty with id: {} was successfully updated", faculty.getFacultyId());

        return updatedFaculty;
    }

    @Transactional
    public void deleteFacultyById(int id) {

        Optional<Faculty> optionalFaculty = facultyRepository.findById(id);

        if (!facultyRepository.existsById(id)) {
            logger.error("Faculty with id: {} not found", id);
            throw new RuntimeException("Faculty with id: " + id + " not found");
        }

        Faculty faculty = optionalFaculty.get();

        clearRelationships(faculty);

        facultyRepository.deleteById(id);

        logger.info("Faculty with id: {} was successfully deleted", id);
    }

}
