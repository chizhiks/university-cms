package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.service.*;

import java.util.List;

@Controller
@RequestMapping("/api/subjects")
@AllArgsConstructor
public class SubjectController {

    private final TeacherService teacherService;
    private final GroupService groupService;
    private final StudentService studentService;
    private final SubjectService subjectService;

    @PostMapping
    public String createSubject(@ModelAttribute Subject subject,
                                @RequestParam(value = "groupIds", required = false) List<Integer> groupIds,
                                @RequestParam(value = "teacherIds", required = false) List<Long> teacherIds,
                                @RequestParam(value = "studentIds", required = false) List<Long> studentIds) {

        Subject savedSubject = subjectService.saveSubject(subject, groupIds, teacherIds, studentIds);

        return "redirect:/api/subjects/" + savedSubject.getSubjectId();
    }

    @PutMapping("/{id}")
    public String updateSubject(@PathVariable("id") int id,
                                @ModelAttribute Subject subject,
                                @RequestParam(value = "groupIds", required = false) List<Integer> groupIds,
                                @RequestParam(value = "teacherIds", required = false) List<Long> teacherIds,
                                @RequestParam(value = "studentIds", required = false) List<Long> studentIds) {

        subjectService.updateSubject(id, subject, groupIds, teacherIds, studentIds);

        return "redirect:/api/subjects/{id}";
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

        return "redirect:/api/subjects";
    }


    @GetMapping("/new")
    public String getCreateSubjectForm(Model model) {
        model.addAttribute("subject", new Subject());
        model.addAttribute("allGroups", groupService.getAllGroups());
        model.addAttribute("allTeachers", teacherService.getAllTeachers());
        model.addAttribute("allStudents", studentService.getAllStudents());
        return "subject/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditSubjectForm(@PathVariable("id") int id, Model model) {
        return subjectService.getSubjectById(id).map(subject -> {
                    model.addAttribute("subject", subject);
                    model.addAttribute("allGroups", groupService.getAllGroups());
                    model.addAttribute("allTeachers", teacherService.getAllTeachers());
                    model.addAttribute("allStudents", studentService.getAllStudents());
                    return "subject/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteSubjectForm(@PathVariable("id") int id, Model model) {
        return subjectService.getSubjectById(id).map(subject -> {
                    model.addAttribute("subject", subject);
                    return "subject/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
