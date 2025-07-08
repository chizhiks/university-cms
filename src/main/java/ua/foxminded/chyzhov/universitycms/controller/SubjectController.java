package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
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
    public String createSubject(@ModelAttribute Subject subject) {

        Subject savedSubject = subjectService.saveSubject(subject);

        return "redirect:/subjects/" + savedSubject.getSubjectId();
    }

    @PostMapping("/{id}/update")
    public String updateSubject(@PathVariable("id") int id, @ModelAttribute Subject subject) {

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

        return subjectService.getSubjectById(id).map(subject -> {
            model.addAttribute("subject", subject);
            return "subject/subject";
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteSubject(@PathVariable("id") int id) {

        subjectService.deleteSubjectById(id);

        return "redirect:/subjects";
    }

}
