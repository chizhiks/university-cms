package ua.foxminded.chyzhov.universitycms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.ClassSession;

@Repository
public interface ClassSessionRepository extends JpaRepository<ClassSession, Integer> {

	@Query("SELECT cs FROM ClassSession cs WHERE cs.subject.subjectId = :subjectId")
	List<ClassSession> findBySubjectId(@Param("subjectId") int subjectId);

	@Query("SELECT cs FROM ClassSession cs WHERE cs.teacher.id = :teacherId")
	List<ClassSession> findByTeacherId(@Param("teacherId") Long teacherId);

	@Query("SELECT cs FROM ClassSession cs WHERE cs.group.groupId = :groupId")
	List<ClassSession> findByGroupId(@Param("groupId") int groupId);

	@Query("SELECT cs FROM ClassSession cs WHERE cs.room.roomId = :roomId")
	List<ClassSession> findByRoomId(@Param("roomId") int roomId);
}