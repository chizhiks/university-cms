package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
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
    public String createFaculty(@RequestBody Faculty faculty) {

        facultyService.saveFaculty(faculty);

        return "redirect:/faculties/";
    }

    @PostMapping("/{id}/update")
    public String updateFaculty(@PathVariable("id") int id, @RequestBody Faculty faculty) {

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

        model.addAttribute("faculty", facultyService.getFacultyById(id));

        return "faculty/faculty";
    }

    @DeleteMapping("/{id}")
    public void deleteFaculty(@PathVariable("id") int id) {
        
        facultyService.deleteFacultyById(id);
    }

}
