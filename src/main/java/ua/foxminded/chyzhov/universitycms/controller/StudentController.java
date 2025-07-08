package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.service.StudentService;

@Controller
@RequestMapping("/api/students")
@AllArgsConstructor
public class StudentController {

    private StudentService studentService;

    @PostMapping
    public String createStudent(@RequestBody Student student) {

        studentService.saveStudent(student);

        return "redirect:/students/";
    }

    @PostMapping("/{id}/update")
    public String updateStudent(@PathVariable Long id, @RequestBody Student student) {

        studentService.updateStudent(id, student);

        return "redirect:/students/{id}";
    }

    @GetMapping
    public String getAllStudents(Model model) {

        model.addAttribute("students", studentService.getAllStudents());

        return "student/students";
    }

    @GetMapping("/{id}")
    public String getStudentById(@PathVariable Long id, Model model) {

        model.addAttribute("student", studentService.getStudentById(id));

        return "student/student";
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {

        studentService.deleteStudentById(id);
    }

}
