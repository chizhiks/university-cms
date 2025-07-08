package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;

@Controller
@RequestMapping("/api/groups")
@AllArgsConstructor
public class GroupController {

    private GroupService groupService;

    @PostMapping
    public String createGroup(@RequestBody Group group) {

        groupService.saveGroup(group);

        return "redirect:/groups/";
    }

    @PostMapping("/{id}/update")
    public String updateGroup(@PathVariable("id") int id, @RequestBody Group group) {

        groupService.updateGroup(id, group);

        return "redirect:/groups/{id}";
    }

    @GetMapping
    public String getAllGroups(Model model) {

        model.addAttribute("groups", groupService.getAllGroups());

        return "group/groups";
    }

    @GetMapping("/{id}")
    public String getGroupById(@PathVariable("id") int id, Model model) {

        model.addAttribute("group", groupService.getGroupById(id));

        return "student/student";
    }

    @DeleteMapping("/{id}")
    public void deleteGroup(@PathVariable("id") int id) {

        groupService.deleteGroupById(id);
    }

}
