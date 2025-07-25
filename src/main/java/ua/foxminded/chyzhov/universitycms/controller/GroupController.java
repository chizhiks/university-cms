package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.apache.catalina.filters.ExpiresFilter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Subject;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;
import ua.foxminded.chyzhov.universitycms.service.SubjectService;

import java.util.List;

@Controller
@RequestMapping("/api/groups")
@AllArgsConstructor
public class GroupController {

    private final FacultyService facultyService;
    private final StudentService studentService;
    private final SubjectService subjectService;
    private final GroupService groupService;

    @PostMapping
    public String createGroup(@ModelAttribute Group group,
                              @RequestParam(value = "facultyId") int facultyId,
                              @RequestParam(value = "studentIds", required = false) List<Long> studentIds,
                              @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        Group savedGroup = groupService.saveGroup(group, facultyId, studentIds, subjectIds);

        return "redirect:/api/groups/" + savedGroup.getGroupId();
    }

    @PutMapping("/{id}")
    public String updateGroup(@PathVariable("id") int id, @ModelAttribute Group group,
                              @RequestParam(value = "facultyId") int facultyId,
                              @RequestParam(value = "studentIds", required = false) List<Long> studentIds,
                              @RequestParam(value = "subjectIds", required = false) List<Integer> subjectIds) {

        groupService.updateGroup(id, group, facultyId, studentIds, subjectIds);

        return "redirect:/api/groups/{id}";
    }

    @GetMapping
    public String getAllGroups(Model model) {

        model.addAttribute("groups", groupService.getAllGroups());

        return "group/groups";
    }

    @GetMapping("/{id}")
    public String getGroupById(@PathVariable("id") int id, Model model) {

        return groupService.getGroupById(id).map(group -> {
                    model.addAttribute("group", group);
                    return "group/group";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteGroup(@PathVariable("id") int id) {

        groupService.deleteGroupById(id);

        return "redirect:/api/groups";
    }

    @GetMapping("/new")
    public String getCreateGroupForm(Model model) {
        model.addAttribute("group", new Group());
        model.addAttribute("allFaculties", facultyService.getAllFaculties());
        model.addAttribute("allStudents", studentService.getAllStudents());
        model.addAttribute("allSubjects", subjectService.getAllSubjects());
        return "group/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditGroupForm(@PathVariable("id") int id, Model model) {
        return groupService.getGroupById(id).map(group -> {
                    model.addAttribute("group", group);
                    model.addAttribute("allFaculties", facultyService.getAllFaculties());
                    model.addAttribute("allStudents", studentService.getAllStudents());
                    model.addAttribute("allSubjects", subjectService.getAllSubjects());
                    return "group/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteGroupForm(@PathVariable("id") int id, Model model) {
        return groupService.getGroupById(id).map(group -> {
                    model.addAttribute("group", group);
                    return "group/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
