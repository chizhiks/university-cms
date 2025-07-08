package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.service.StudentService;

@Controller
@RequestMapping("/api/students")
@AllArgsConstructor
public class StudentController {

    private StudentService studentService;

    @PostMapping
    public String createStudent(@ModelAttribute Student student) {

        Student savedStudent = studentService.saveStudent(student);

        return "redirect:/students/" + savedStudent.getId();
    }

    @PostMapping("/{id}/update")
    public String updateStudent(@PathVariable("id") Long id, @ModelAttribute Student student) {

        studentService.updateStudent(id, student);

        return "redirect:/students/{id}";
    }

    @GetMapping
    public String getAllStudents(Model model) {

        model.addAttribute("students", studentService.getAllStudents());

        return "student/students";
    }

    @GetMapping("/{id}")
    public String getStudentById(@PathVariable("id") Long id, Model model) {

        return studentService.getStudentById(id).map(student -> {
            model.addAttribute("student", student);
            return "student/student";
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable("id") Long id) {

        studentService.deleteStudentById(id);

        return "redirect:/students";
    }

}
