package ua.foxminded.chyzhov.universitycms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.Teacher;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

	List<Teacher> findByPosition(String position);

	@Query("SELECT t FROM Teacher t JOIN t.person p WHERE p.lastName = :lastName")
	List<Teacher> findByLastName(@Param("lastName") String lastName);

	@Query("SELECT t FROM Teacher t JOIN t.department d WHERE d.departmentId = :departmentId")
	List<Teacher> findByDepartmentId(@Param("departmentId") int departmentId);

	@Query("SELECT t FROM Teacher t JOIN t.subjects s WHERE s.subjectId = :subjectId")
	List<Teacher> findBySubjectId(@Param("subjectId") int subjectId);

}
