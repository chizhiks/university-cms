package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;

@Service
@AllArgsConstructor
public class TeacherService {

	private TeacherRepository teacherRepository;

	public Teacher saveTeacher(Teacher teacher) {
		return teacherRepository.save(teacher);
	}

	public List<Teacher> getAllTeachers() {
		return teacherRepository.findAll();
	}

	public Optional<Teacher> getTeacherById(Long id) {
		return teacherRepository.findById(id);
	}

	public List<Teacher> getTeachersByLastName(String lastName) {
		return teacherRepository.findByLastName(lastName);
	}

	public List<Teacher> getTeachersByDepartmentId(int departmentId) {
		return teacherRepository.findByDepartmentId(departmentId);
	}

	public List<Teacher> getTeachersByPosition(String position) {
		return teacherRepository.findByPosition(position);
	}

	public List<Teacher> getTeachersBySubjectId(int subjectId) {
		return teacherRepository.findBySubjectId(subjectId);
	}

	public Teacher updateTeacher(Long id, Teacher teacherDetails) {
		Teacher teacher = teacherRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Teacher with id: " + id + " not found"));

		teacher.setPosition(teacherDetails.getPosition());
		teacher.setDepartment(teacherDetails.getDepartment());
		teacher.setSubjects(teacherDetails.getSubjects());

		return teacherRepository.save(teacher);
	}

	public void deleteTeacherById(Long id) {
		if (!teacherRepository.existsById(id)) {
			throw new RuntimeException("Teacher with id: " + id + " not found");
		}

		teacherRepository.deleteById(id);
	}

}
