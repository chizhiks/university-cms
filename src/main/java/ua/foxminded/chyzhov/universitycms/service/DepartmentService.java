package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.repository.DepartmentRepository;
import ua.foxminded.chyzhov.universitycms.repository.FacultyRepository;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);
    private final FacultyRepository facultyRepository;
    private final TeacherRepository teacherRepository;

    @Transactional
    public Department saveDepartment(Department department, int facultyId, List<Long> teacherIds) {

        if (departmentRepository.existsByDepartmentName(department.getDepartmentName())) {
            logger.error("Department with name: " + department.getDepartmentName() + " already exists");
            throw new RuntimeException("Department with name: " + department.getDepartmentName() + " already exists");
        }
        
        assignFaculty(department, facultyId);

        Department savedDepartment = departmentRepository.save(department);

        assignTeachers(savedDepartment, teacherIds);

        logger.info("Department with id: {} was successfully saved", savedDepartment.getDepartmentId());

        return savedDepartment;
    }

    private void assignFaculty(Department department, int facultyId) {

        Optional<Faculty> facultyOptional = facultyRepository.findById(facultyId);

        if (facultyOptional.isPresent()) {

            Faculty faculty = facultyOptional.get();

            department.setFaculty(faculty);

            if (!faculty.getDepartments().contains(department)) {
                faculty.getDepartments().add(department);
            }
            logger.info("Assigned faculty with id: {} to department with id: {}", faculty.getFacultyId(), department.getDepartmentId());
        }
    }

    private void assignTeachers(Department department, List<Long> teacherIds) {

        if (teacherIds != null && !teacherIds.isEmpty()) {

            List<Teacher> teachers = teacherRepository.findAllById(teacherIds);

            department.setTeachers(teachers);

            for (Teacher teacher : teachers) {
                if (teacher.getDepartment() == null || teacher.getDepartment() != department) {
                    teacher.setDepartment(department);
                }
            }
            logger.info("Assigned {} teachers to department with id: {}", teachers.size(), department.getDepartmentId());
        }
    }

    public List<Department> getAllDepartments() {

        List<Department> departments = departmentRepository.findAll();

        logger.info("{} departments were successfully found", departments.size());

        return departments;
    }

    public Optional<Department> getDepartmentById(int id) {

        Optional<Department> department = departmentRepository.findById(id);

        if (department.isPresent()) {
            logger.info("Department with id: {} was successfully found", id);
        } else {
            logger.warn("Department witn id: {} not found", id);
        }

        return department;
    }

    public Optional<Department> getDepartmentByName(String name) {

        Optional<Department> department = departmentRepository.findByDepartmentName(name);

        if (department.isPresent()) {
            logger.info("Department with id: {} was successfully found by name: {}", department.get().getDepartmentId(), name);
        } else {
            logger.warn("Department witn name: {} not found", name);
        }

        return department;
    }

    @Transactional
    public Department updateDepartment(int id, Department departmentDetails, int facultyId, List<Long> teacherIds) {

        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isEmpty()) {
            logger.error("Department with id: {} not found", id);
            throw new RuntimeException("Department with id: " + id + " not found");
        }

        Department department = optionalDepartment.get();

        logger.info("Department with id: {} was successfully found to update", department.getDepartmentId());

        department.setDepartmentName(departmentDetails.getDepartmentName());

        assignRelationships(department, facultyId, teacherIds);

        Department updatedDepartment = departmentRepository.save(department);

        logger.info("Department with id: {} was successfully updated", department.getDepartmentId());

        return updatedDepartment;
    }

    private void clearRelationships(Department department) {

        clearFaculty(department);
        clearTeachers(department);
    }

    private void clearTeachers (Department department) {

        if (department.getTeachers() != null && !department.getTeachers().isEmpty()) {
            for (Teacher teacher : department.getTeachers()) {
                teacher.setDepartment(null);
            }

            department.getTeachers().clear();
        }
    }

    private void clearFaculty (Department department) {

        if (department.getFaculty() != null) {

            department.getFaculty().getDepartments().remove(department);

            department.setFaculty(null);
        }
    }

    private void assignRelationships(Department department, int facultyId, List<Long> teacherIds) {

        assignFaculty(department, facultyId);
        assignTeachers(department, teacherIds);
    }

    @Transactional
    public void deleteDepartmentById(int id) {

        Optional<Department> departmentOptional = departmentRepository.findById(id);

        if (!departmentRepository.existsById(id)) {
            logger.error("Department with id: {} not found", id);
            throw new RuntimeException("Department with id: " + id + " not found");
        }

        Department department = departmentOptional.get();

        clearRelationships(department);

        departmentRepository.deleteById(id);

        logger.info("Department with id: {} was successfully deleted", id);
    }

}
