package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;
import ua.foxminded.chyzhov.universitycms.service.UserService;

import java.util.List;

@Controller
@RequestMapping("/api/teachers")
@AllArgsConstructor
public class TeacherController {

    private final DepartmentService departmentService;
    private final TeacherService teacherService;
    private final UserService userService;
    private final SubjectService subjectService;

    @PostMapping
    public String createTeacher(@ModelAttribute Teacher teacher,
                                @RequestParam(value = "userId") Long userId,
                                @RequestParam(value = "departmentId", required = false) Integer departmentId,
                                @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        Teacher savedTeacher = teacherService.saveTeacher(teacher, userId, departmentId, subjectIds);

        return "redirect:/api/teachers/" + savedTeacher.getId();
    }

    @PutMapping("/{id}")
    public String updateTeacher(@PathVariable("id") Long id, @ModelAttribute Teacher teacher,
                                @RequestParam(value = "departmentId", required = false) Integer departmentId,
                                @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        teacherService.updateTeacher(id, teacher, departmentId, subjectIds);

        return "redirect:/api/teachers/{id}";
    }

    @GetMapping
    public String getAllTeacher(Model model) {

        model.addAttribute("teachers", teacherService.getAllTeachers());

        return "teacher/teachers";
    }

    @GetMapping("/{id}")
    public String getTeacherById(@PathVariable("id") Long id, Model model) {

        return teacherService.getTeacherById(id).map(teacher -> {
            model.addAttribute("teacher", teacher);
            return "teacher/teacher";
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteTeacher(@PathVariable("id") Long id) {

        teacherService.deleteTeacherById(id);

        return "redirect:/api/teachers";
    }

    @GetMapping("/new")
    public String getCreateTeacherForm(@RequestParam(value = "userId", required = false) Long userId, Model model) {
        model.addAttribute("teacher", new Teacher());

        if (userId != null) {
            model.addAttribute("selectedUserId", userId);
            model.addAttribute("freeUsers", List.of(userService.getUserById(userId).orElse(null)));
        } else {
            model.addAttribute("freeUsers", userService.getFreeUsers());
        }

        model.addAttribute("allDepartments", departmentService.getAllDepartments());
        model.addAttribute("allSubjects", subjectService.getAllSubjects());
        return "teacher/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditTeacherForm(@PathVariable("id") Long id, Model model) {
        return teacherService.getTeacherById(id).map(teacher -> {
                    model.addAttribute("teacher", teacher);
                    model.addAttribute("allDepartments", departmentService.getAllDepartments());
                    model.addAttribute("allSubjects", subjectService.getAllSubjects());
                    return "teacher/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteTeacherForm(@PathVariable("id") Long id, Model model) {
        return teacherService.getTeacherById(id).map(teacher -> {
                    model.addAttribute("teacher", teacher);
                    return "teacher/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
