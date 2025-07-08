package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.entity.Faculty;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;

@Controller
@RequestMapping("/api/faculties")
@AllArgsConstructor
public class FacultyController {

    private FacultyService facultyService;

    @PostMapping
    public String createFaculty(@ModelAttribute Faculty faculty) {

        Faculty savedFaculty = facultyService.saveFaculty(faculty);

        return "redirect:/faculties/" + savedFaculty.getFacultyId();
    }

    @PostMapping("/{id}/update")
    public String updateFaculty(@PathVariable("id") int id, @ModelAttribute Faculty faculty) {

        facultyService.updateFaculty(id, faculty);

        return "redirect:/faculties/{id}";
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

        return "redirect:/faculties";
    }

}
