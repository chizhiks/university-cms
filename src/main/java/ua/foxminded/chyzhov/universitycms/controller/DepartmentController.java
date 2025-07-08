package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Department;
import ua.foxminded.chyzhov.universitycms.service.DepartmentService;

@Controller
@RequestMapping("/api/departments")
@AllArgsConstructor
public class DepartmentController {

    private DepartmentService departmentService;

    @PostMapping
    public String createDepartment(@ModelAttribute Department department) {

        Department savedDepartment = departmentService.saveDepartment(department);

        return "redirect:/departments/" + savedDepartment.getDepartmentId();
    }

    @PostMapping("/{id}/update")
    public String updateDepartment(@PathVariable("id") int id, @ModelAttribute Department department) {

        departmentService.updateDepartment(id, department);

        return "redirect:/departments/{id}";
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

        return "redirect:/departments";
    }

}
