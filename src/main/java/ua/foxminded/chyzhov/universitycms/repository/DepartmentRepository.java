package ua.foxminded.chyzhov.universitycms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

}
