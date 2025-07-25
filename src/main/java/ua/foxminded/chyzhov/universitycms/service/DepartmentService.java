package ua.foxminded.chyzhov.universitycms.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.repository.DepartmentRepository;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    @Transactional(readOnly = true)
    public Department saveDepartment(Department department) {

        if (departmentRepository.existsByDepartmentName(department.getDepartmentName())) {
            logger.error("Department with name: " + department.getDepartmentName() + " already exists");
            throw new RuntimeException("Department with name: " + department.getDepartmentName() + " already exists");
        }

        Department savedDepartment = departmentRepository.save(department);

        logger.info("Department with id: {} was successfully saved", savedDepartment.getDepartmentId());

        return savedDepartment;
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

    @Transactional(readOnly = true)
    public Department updateDepartment(int id, Department departmentDetails) {

        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isEmpty()) {
            logger.error("Department with id: {} not found", id);
            throw new RuntimeException("Department with id: " + id + " not found");
        }

        Department department = optionalDepartment.get();

        logger.info("Department with id: {} was successfully found to update", department.getDepartmentId());

        department.setDepartmentName(departmentDetails.getDepartmentName());

        Department updatedDepartment = departmentRepository.save(department);

        logger.info("Department with id: {} was successfully updated", department.getDepartmentId());

        return updatedDepartment;
    }

    @Transactional(readOnly = true)
    public void deleteDepartmentById(int id) {
        if (!departmentRepository.existsById(id)) {
            logger.error("Department with id: {} not found", id);
            throw new RuntimeException("Department with id: " + id + " not found");
        }

        departmentRepository.deleteById(id);

        logger.info("Department with id: {} was successfully deleted", id);
    }

}
