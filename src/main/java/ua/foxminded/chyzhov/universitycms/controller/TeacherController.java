package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

@Controller
@RequestMapping("/api/teachers")
@AllArgsConstructor
public class TeacherController {

    private TeacherService teacherService;

    @PostMapping
    public String createTeacher(@RequestBody Teacher teacher) {

        teacherService.saveTeacher(teacher);

        return "redirect:/teachers/";
    }

    @PostMapping("/{id}/update")
    public String updateTeacher(@PathVariable("id") Long id, @RequestBody Teacher teacher) {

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

        model.addAttribute("teacher", teacherService.getTeacherById(id));

        return "teacher/teacher";
    }

    @DeleteMapping("/{id}")
    public void deleteTeacher(@PathVariable("id") Long id) {

        teacherService.deleteTeacherById(id);
    }

}
