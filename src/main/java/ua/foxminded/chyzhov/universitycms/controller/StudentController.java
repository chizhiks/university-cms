package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;
import ua.foxminded.chyzhov.universitycms.service.UserService;

import java.util.List;

@Controller
@RequestMapping("/api/students")
@AllArgsConstructor
public class StudentController {

    private final UserService userService;
    private final GroupService groupService;
    private final StudentService studentService;
    private final SubjectService subjectService;

    @PostMapping
    public String createStudent(@ModelAttribute Student student,
                                @RequestParam(value = "userId") Long userId,
                                @RequestParam(value = "groupId", required = false) Integer groupId,
                                @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        Student savedStudent = studentService.saveStudent(student, userId, groupId, subjectIds);

        return "redirect:/api/students/" + savedStudent.getId();
    }

    @PutMapping("/{id}")
    public String updateStudent(@PathVariable("id") Long id, @ModelAttribute Student student,
                                @RequestParam(value = "groupId", required = false) Integer groupId,
                                @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        studentService.updateStudent(id, student, groupId, subjectIds);

        return "redirect:/api/students/{id}";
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

        return "redirect:/api/students";
    }

    @GetMapping("/new")
    public String getCreateStudentForm(@RequestParam(value = "userId", required = false) Long userId, Model model) {
        model.addAttribute("student", new Student());

        if (userId != null) {
            model.addAttribute("selectedUserId", userId);
            model.addAttribute("freeUsers", List.of(userService.getUserById(userId).orElse(null)));
        } else {
            model.addAttribute("freeUsers", userService.getFreeUsers());
        }

        model.addAttribute("allGroups", groupService.getAllGroups());
        model.addAttribute("allSubjects", subjectService.getAllSubjects());
        return "student/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditStudentForm(@PathVariable("id") Long id, Model model) {
        return studentService.getStudentById(id).map(student -> {
                    model.addAttribute("student", student);
                    model.addAttribute("allGroups", groupService.getAllGroups());
                    model.addAttribute("allSubjects", subjectService.getAllSubjects());
                    return "student/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteStudentForm(@PathVariable("id") Long id, Model model) {
        return studentService.getStudentById(id).map(student -> {
                    model.addAttribute("student", student);
                    return "student/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
