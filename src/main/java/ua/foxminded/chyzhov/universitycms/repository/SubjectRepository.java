package ua.foxminded.chyzhov.universitycms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.Subject;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Integer> {

	Optional<Subject> findBySubjectName(String subjectName);

	List<Subject> findByCredits(int credits);

	boolean existsBySubjectName(String subjectName);

	@Query("SELECT s FROM Subject s JOIN s.groups g WHERE g.groupId = :groupId ")
	List<Subject> findByGroupId(@Param("groupId") int groupId);

	@Query("SELECT s FROM Subject c JOIN s.teachers t WHERE t.id = :teacherId")
	List<Subject> findByTeacherId(@Param("teacherId") Long teacherId);

}
