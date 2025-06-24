package ua.foxminded.chyzhov.universitycms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.ClassSession;

@Repository
public interface ClassSessionRepository extends JpaRepository<ClassSession, Integer> {

	@Query("SELECT cs FROM ClassSession cs JOIN cs.subject s WHERE s.subjectId = :subjectId")
	List<ClassSession> findBySubjectId(@Param("subjectId") int subjectId);

	@Query("SELECT cs FROM ClassSession cs JOIN cs.teacher t WHERE t.id = :teacherId")
	List<ClassSession> findByTeacherId(@Param("teacherId") Long teacherId);

	@Query("SELECT cs FROM ClassSession cs JOIN cs.group g WHERE g.groupId = :groupId")
	List<ClassSession> findByGroupId(@Param("groupId") int groupId);

	@Query("SELECT cs FROM ClassSession cs JOIN cs.room r WHERE r.roomId = :roomId")
	List<ClassSession> findByRoomId(@Param("roomId") int roomId);

	@Query("SELECT cs FROM ClassSession cs JOIN cs.timeSlot ts WHERE ts.timeSlotId = :timeSlotId")
	List<ClassSession> findByTimeSlotId(@Param("timeSlotId") int timeSlotId);

	@Query("SELECT cs FROM ClassSession cs WHERE cs.teacher.id = :teacherId AND cs.timeSlot.dayOfWeek = :dayOfWeek")
	List<ClassSession> findByTeacherAndDayOfWeek(@Param("teacherId") Long teacherId,
			@Param("dayOfWeek") String dayOfWeek);

	@Query("SELECT cs FROM ClassSession cs WHERE cs.group.groupId = :groupId AND cs.timeSlot.dayOfWeek = :dayOfWeek")
	List<ClassSession> findByGroupAndDayOfWeek(@Param("groupId") int groupId, @Param("dayOfWeek") String dayOfWeek);

}
