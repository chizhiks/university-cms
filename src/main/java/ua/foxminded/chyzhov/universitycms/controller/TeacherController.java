package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

@Controller
@RequestMapping("/api/teachers")
@AllArgsConstructor
public class TeacherController {

    private TeacherService teacherService;

    @PostMapping
    public String createTeacher(@ModelAttribute Teacher teacher) {

        Teacher savedTeacher = teacherService.saveTeacher(teacher);

        return "redirect:/teachers/" + savedTeacher.getId();
    }

    @PostMapping("/{id}/update")
    public String updateTeacher(@PathVariable("id") Long id, @ModelAttribute Teacher teacher) {

        teacherService.updateTeacher(id, teacher);

        return "redirect:/teachers/{id}";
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

        return "redirect:/teachers";
    }

}
