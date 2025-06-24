package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.repository.FacultyRepository;

@Service
@AllArgsConstructor
public class FacultyService {

	private FacultyRepository facultyRepository;

	public Faculty saveFaculty(Faculty faculty) {
		if (facultyRepository.existsByFacultyName(faculty.getFacultyName())) {
			throw new RuntimeException("Faculty with name: " + faculty.getFacultyName() + " already exists");
		}
		return facultyRepository.save(faculty);
	}

	public List<Faculty> getAllFaculties() {
		return facultyRepository.findAll();
	}

	public Optional<Faculty> getFacultyById(int id) {
		return facultyRepository.findById(id);
	}

	public Optional<Faculty> getFacultyByName(String name) {
		return facultyRepository.findByFacultyName(name);
	}

	public Faculty updateFaculty(int id, Faculty facultyDetails) {
		Faculty faculty = facultyRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Faculty with id: " + id + " not found"));

		faculty.setFacultyName(facultyDetails.getFacultyName());
		return facultyRepository.save(faculty);
	}

	public void deleteFacultyById(int id) {
		if (facultyRepository.existsById(id)) {
			throw new RuntimeException("Faculty with id: " + id + " not found");
		}

		facultyRepository.deleteById(id);
	}

}
