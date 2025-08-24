package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;
import ua.foxminded.chyzhov.universitycms.service.FacultyService;
import ua.foxminded.chyzhov.universitycms.service.TeacherService;

import java.util.List;

@Controller
@RequestMapping("/api/departments")
@AllArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;
    private final FacultyService facultyService;
    private TeacherService teacherService;

    @PostMapping
    public String createDepartment(@ModelAttribute Department department,
                                   @RequestParam(value = "facultyId") int facultyId,
                                   @RequestParam(value = "teacherIds", required = false) List<Long> teacherIds) {

        Department savedDepartment = departmentService.saveDepartment(department, facultyId, teacherIds);

        return "redirect:/api/departments/" + savedDepartment.getDepartmentId();
    }

    @PutMapping("/{id}")
    public String updateDepartment(@PathVariable("id") int id, @ModelAttribute Department department,
                                   @RequestParam(value = "facultyId") int facultyId,
                                   @RequestParam(value = "teacherIds", required = false) List<Long> teacherIds) {

        departmentService.updateDepartment(id, department, facultyId, teacherIds);

        return "redirect:/api/departments/{id}";
    }

    @GetMapping
    public String getAllDepartments(Model model) {

        model.addAttribute("departments", departmentService.getAllDepartments());

        return "department/departments";
    }

    @GetMapping("/{id}")
    public String getDepartmentById(@PathVariable("id") int id, Model model) {

        return departmentService.getDepartmentById(id)
                .map(department -> {
                    model.addAttribute("department", department);
                    return "department/department";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable("id") int id) {

        departmentService.deleteDepartmentById(id);

        return "redirect:/api/departments";
    }

    @GetMapping("/new")
    public String getCreateDepartmentForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("allFaculties", facultyService.getAllFaculties());
        model.addAttribute("allTeachers", teacherService.getAllTeachers());

        return "department/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditDepartmentForm(@PathVariable("id") int id, Model model) {
        return departmentService.getDepartmentById(id).map(department -> {
                    model.addAttribute("department", department);
                    model.addAttribute("allFaculties", facultyService.getAllFaculties());
                    model.addAttribute("allTeachers", teacherService.getAllTeachers());

                    return "department/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteDepartmentForm(@PathVariable("id") int id, Model model) {
        return departmentService.getDepartmentById(id).map(department -> {
                    model.addAttribute("department", department);
                    return "department/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
