package ua.foxminded.chyzhov.universitycms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

	List<Student> findByGradeYear(int gradeYear);

	@Query("SELECT s FROM Student s WHERE s.group.groupId = :groupId")
	List<Student> findByGroupId(@Param("groupId") int groupId);

	@Query("SELECT s FROM Student s WHERE s.person.lastName = :lastName")
	List<Student> findByLastName(@Param("lastName") String lastName);

	@Query("SELECT s FROM Student s JOIN s.subjects sub WHERE sub.subjectId = :subjectId")
	List<Student> findBySubjectId(@Param("subjectId") int subjectId);

	@Query("SELECT COUNT(s) FROM Student s WHERE s.group.groupId = :groupId")
	int countByGroupId(@Param("groupId") int groupId);

}
