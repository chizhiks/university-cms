package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;

@Controller
@RequestMapping("/api/subjects")
@AllArgsConstructor
public class SubjectController {

    private SubjectService subjectService;

    @PostMapping
    public String createSubject(@RequestBody Subject subject) {

        subjectService.saveSubject(subject);

        return "redirect:/subjects/";
    }

    @PostMapping("/{id}/update")
    public String updateSubject(@PathVariable("id") int id, @RequestBody Subject subject) {

        subjectService.updateSubject(id, subject);

        return "redirect:/subjects/{id}";
    }

    @GetMapping
    public String getAllSubjects(Model model) {

        model.addAttribute("subjects", subjectService.getAllSubjects());

        return "subject/subjects";
    }

    @GetMapping("/{id}")
    public String getSubjectById(@PathVariable("id") int id, Model model) {

        model.addAttribute("subject", subjectService.getSubjectById(id));

        return "subject/subject";
    }

    @DeleteMapping("/{id}")
    public void deleteSubject(@PathVariable("id") int id) {

        subjectService.deleteSubjectById(id);
    }

}
