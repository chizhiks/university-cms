package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;

@Service
@AllArgsConstructor
public class SubjectService {

    private SubjectRepository subjectRepository;

    private static final Logger logger = LoggerFactory.getLogger(SubjectService.class);

    @Transactional(readOnly = true)
    public Subject saveSubject(Subject subject) {

        if (subjectRepository.existsBySubjectName(subject.getSubjectName())) {
            logger.error("Subject with name: {} already exists", subject.getSubjectName());
            throw new RuntimeException("Subject with name " + subject.getSubjectName() + " already exists");
        }

        Subject savedSubject = subjectRepository.save(subject);

        logger.info("Subject with id: {} was successfully saved", savedSubject.getSubjectId());

        return savedSubject;
    }

    public List<Subject> getAllSubjects() {

        List<Subject> subjects = subjectRepository.findAll();

        logger.info("{} subjects were found", subjects.size());

        return subjects;
    }

    public Optional<Subject> getSubjectById(int subjectId) {

        Optional<Subject> subject = subjectRepository.findById(subjectId);

        if (subject.isPresent()) {
            logger.info("Subject with id: {} was successfully found", subjectId);
        } else {
            logger.warn("Subject with id: {] not found", subjectId);
        }

        return subject;
    }

    public Optional<Subject> getSubjectByName(String subjectName) {

        Optional<Subject> subject = subjectRepository.findBySubjectName(subjectName);

        if (subject.isPresent()) {
            logger.info("Subject with id: {} was successfully found by subjectName: {}", subject.get().getSubjectId(),
                    subjectName);
        } else {
            logger.warn("Subject with subjectName: {] not found", subjectName);
        }

        return subject;
    }

    public List<Subject> getSubjectsByCredits(int credits) {

        List<Subject> subjects = subjectRepository.findByCredits(credits);

        logger.info("{} subjects were found by credits: {}", subjects.size(), credits);

        return subjects;
    }

    public List<Subject> getSubjectByGroupId(int groupId) {

        List<Subject> subjects = subjectRepository.findByGroupId(groupId);

        logger.info("{} subjects were found by groupId: {}", subjects.size(), groupId);

        return subjects;
    }

    public List<Subject> getSubjectsByTeacherId(Long teacherId) {

        List<Subject> subjects = subjectRepository.findByTeacherId(teacherId);

        logger.info("{} subjects were found by teacherId: {}", subjects.size(), teacherId);

        return subjects;
    }

    @Transactional(readOnly = true)
    public Subject updateSubject(int id, Subject subjectDetails) {
        Optional<Subject> optionalSubject = subjectRepository.findById(id);

        if (optionalSubject.isEmpty()) {
            logger.error("Subject with id: {} not found", id);
            throw new RuntimeException("Subject with id: " + id + " not found");
        }

        Subject subject = optionalSubject.get();

        logger.info("Subject with id: {} was successfully found to update", subject.getSubjectId());

        subject.setSubjectName(subjectDetails.getSubjectName());
        subject.setCredits(subjectDetails.getCredits());

        Subject updatedSubject = subjectRepository.save(subject);

        logger.info("Subject with id: {} was successfully updated", updatedSubject.getSubjectId());

        return updatedSubject;
    }

    @Transactional(readOnly = true)
    public void deleteSubjectById(int id) {
        if (!subjectRepository.existsById(id)) {
            logger.error("Subject with id: {} not found", id);
            throw new RuntimeException("Subject with id: " + id + " not found");
        }

        subjectRepository.deleteById(id);

        logger.info("Subject with id: {} was successfully deleted", id);
    }

}
