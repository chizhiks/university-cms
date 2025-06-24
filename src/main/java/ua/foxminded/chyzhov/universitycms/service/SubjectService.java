package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.repository.SubjectRepository;

@Service
@AllArgsConstructor
public class SubjectService {

	private SubjectRepository subjectRepository;

	public Subject saveSubject(Subject subject) {
		if (subjectRepository.existsBySubjectName(subject.getSubjectName())) {
			throw new RuntimeException("Subject with name " + subject.getSubjectName() + " already exists");
		}
		return subjectRepository.save(subject);
	}

	public List<Subject> getAllSubjects() {
		return subjectRepository.findAll();
	}

	public Optional<Subject> getSubjectById(int subjectId) {
		return subjectRepository.findById(subjectId);
	}

	public Optional<Subject> getSubjectByName(String subjectName) {
		return subjectRepository.findBySubjectName(subjectName);
	}

	public List<Subject> getSubjectsByCredits(int credits) {
		return subjectRepository.findByCredits(credits);
	}

	public List<Subject> getSubjectByGroupId(int groupId) {
		return subjectRepository.findByGroupId(groupId);
	}

	public List<Subject> getSubjectsByTeacherId(Long teacherId) {
		return subjectRepository.findByTeacherId(teacherId);
	}

	public Subject updateSubject(int id, Subject subjectDetails) {
		Subject subject = subjectRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Subject with id: " + id + " not found"));

		subject.setSubjectName(subjectDetails.getSubjectName());
		subject.setCredits(subjectDetails.getCredits());

		return subjectRepository.save(subject);
	}

	public void deleteSubjectById(int id) {
		if (!subjectRepository.existsById(id)) {
			throw new RuntimeException("Subject with id: " + id + " not found");
		}

		subjectRepository.deleteById(id);
	}

}
