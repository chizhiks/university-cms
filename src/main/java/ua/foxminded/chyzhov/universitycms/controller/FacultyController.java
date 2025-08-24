package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.GroupService;

import java.util.List;

@Controller
@RequestMapping("/api/faculties")
@AllArgsConstructor
public class FacultyController {

    private final FacultyService facultyService;
    private final DepartmentService departmentService;
    private final GroupService groupService;

    @PostMapping
    public String createFaculty(@ModelAttribute Faculty faculty,
                                @RequestParam(value = "departmentIds", required = false) List<Integer> departmentIds,
                                @RequestParam(value = "groupIds", required = false) List<Integer> groupIds) {

        Faculty savedFaculty = facultyService.saveFaculty(faculty, departmentIds, groupIds);

        return "redirect:/api/faculties/" + savedFaculty.getFacultyId();
    }

    @PutMapping("/{id}")
    public String updateFaculty(@PathVariable("id") int id, @ModelAttribute Faculty faculty,
                                @RequestParam(value = "departmentIds", required = false) List<Integer> departmentIds,
                                @RequestParam(value = "groupIds", required = false) List<Integer> groupIds) {

        facultyService.updateFaculty(id, faculty, departmentIds, groupIds);

        return "redirect:/api/faculties/{id}";
    }

    @GetMapping
    public String getAllFaculties(Model model) {

        model.addAttribute("faculties", facultyService.getAllFaculties());

        return "faculty/faculties";
    }

    @GetMapping("/{id}")
    public String getFacultyById(@PathVariable("id") int id, Model model) {

        return facultyService.getFacultyById(id)
                .map(faculty -> {
                    model.addAttribute("faculty", faculty);
                    return "faculty/faculty";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteFaculty(@PathVariable("id") int id) {

        facultyService.deleteFacultyById(id);

        return "redirect:/api/faculties";
    }

    @GetMapping("/new")
    public String getCreateFacultyForm(Model model) {
        model.addAttribute("faculty", new Faculty());
        model.addAttribute("allDepartments", departmentService.getAllDepartments());
        model.addAttribute("allGroups", groupService.getAllGroups());

        return "faculty/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditFacultyForm(@PathVariable("id") int id, Model model) {
        return facultyService.getFacultyById(id).map(faculty -> {
                    model.addAttribute("faculty", faculty);
                    model.addAttribute("allDepartments", departmentService.getAllDepartments());
                    model.addAttribute("allGroups", groupService.getAllGroups());

                    return "faculty/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteFacultyForm(@PathVariable("id") int id, Model model) {
        return facultyService.getFacultyById(id).map(faculty -> {
                    model.addAttribute("faculty", faculty);
                    return "faculty/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
