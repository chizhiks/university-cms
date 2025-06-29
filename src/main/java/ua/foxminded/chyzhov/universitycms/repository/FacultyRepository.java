package ua.foxminded.chyzhov.universitycms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ua.foxminded.chyzhov.universitycms.entity.Faculty;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Integer> {

	Optional<Faculty> findByFacultyName(String name);

	boolean existsByFacultyName(String facultyName);

}
