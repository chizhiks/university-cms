package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;

@Service
@AllArgsConstructor
public class StudentService {

	private StudentRepository studentRepository;

	public Student saveStudent(Student student) {
		return studentRepository.save(student);
	}

	public List<Student> getAllStudents() {
		return studentRepository.findAll();
	}

	public Optional<Student> getStudentById(Long id) {
		return studentRepository.findById(id);
	}

	public List<Student> getStudentsByLastName(String lastName) {
		return studentRepository.findByLastName(lastName);
	}

	public List<Student> getStudentsByGroupId(int groupId) {
		return studentRepository.findByGroupId(groupId);
	}

	public List<Student> getStudentsByGradeYear(int gradeYear) {
		return studentRepository.findByGradeYear(gradeYear);
	}

	public List<Student> getStudentsBySubjectId(int subjectId) {
		return studentRepository.findBySubjectId(subjectId);
	}

	public int getStudentCountByGroupId(int groupId) {
		return studentRepository.countByGroupId(groupId);
	}

	public Student updateStudent(Long id, Student studentDetails) {
		Student student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Student with id: " + id + " not found"));

		student.setGradeYear(studentDetails.getGradeYear());
		student.setGroup(studentDetails.getGroup());
		student.setSubjects(studentDetails.getSubjects());

		return studentRepository.save(student);
	}

	public void deleteStudentById(Long id) {
		if (!studentRepository.existsById(id)) {
			throw new RuntimeException("Student with id: " + id + " not found");
		}

		studentRepository.deleteById(id);
	}

}
