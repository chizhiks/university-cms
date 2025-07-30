package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.repository.FacultyRepository;

@Service
@AllArgsConstructor
public class FacultyService {

    private final FacultyRepository facultyRepository;

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    @Transactional(readOnly = true)
    public Faculty saveFaculty(Faculty faculty) {

        if (facultyRepository.existsByFacultyName(faculty.getFacultyName())) {
            logger.error("Faculty with name: " + faculty.getFacultyName() + " already exists");
            throw new RuntimeException("Faculty with name: " + faculty.getFacultyName() + " already exists");
        }

        Faculty savedFaculty = facultyRepository.save(faculty);

        logger.info("Faculty with id: {} was successfully saved", savedFaculty.getFacultyId());

        return savedFaculty;
    }

    public List<Faculty> getAllFaculties() {

        List<Faculty> faculties = facultyRepository.findAll();

        logger.info("{} faculties were successfully found", faculties.size());

        return faculties;
    }

    public Optional<Faculty> getFacultyById(int id) {

        Optional<Faculty> faculty = facultyRepository.findById(id);

        if (faculty.isPresent()) {
            logger.info("Faculty with id: {} was successfully found", id);
        } else {
            logger.warn("Faculty witn id: {} not found", id);
        }

        return faculty;
    }

    public Optional<Faculty> getFacultyByName(String name) {

        Optional<Faculty> faculty = facultyRepository.findByFacultyName(name);

        if (faculty.isPresent()) {
            logger.info("Faculty with id: {} was successfully found by name: {}", faculty.get().getFacultyId(), name);
        } else {
            logger.warn("Faculty witn name: {} not found", name);
        }

        return faculty;
    }

    @Transactional(readOnly = true)
    public Faculty updateFaculty(int id, Faculty facultyDetails) {

        Optional<Faculty> optionalFaculty = facultyRepository.findById(id);

        if (optionalFaculty.isEmpty()) {
            logger.error("Faculty with id: {} not found", id);
            throw new RuntimeException("Faculty with id: " + id + " not found");
        }

        Faculty faculty = optionalFaculty.get();

        logger.info("Faculty with id: {} was successfully found to update", faculty.getFacultyId());

        faculty.setFacultyName(facultyDetails.getFacultyName());

        Faculty updatedFaculty = facultyRepository.save(faculty);

        logger.info("Faculty with id: {} was successfully updated", faculty.getFacultyId());

        return updatedFaculty;
    }

    @Transactional(readOnly = true)
    public void deleteFacultyById(int id) {
        if (!facultyRepository.existsById(id)) {
            logger.error("Faculty with id: {} not found", id);
            throw new RuntimeException("Faculty with id: " + id + " not found");
        }

        facultyRepository.deleteById(id);

        logger.info("Faculty with id: {} was successfully deleted", id);
    }

}
