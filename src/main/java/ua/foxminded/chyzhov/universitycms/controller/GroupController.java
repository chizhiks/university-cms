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
import ua.foxminded.chyzhov.universitycms.service.GroupService;
import ua.foxminded.chyzhov.universitycms.service.StudentService;

@Controller
@RequestMapping("/api/groups")
@AllArgsConstructor
public class GroupController {

    private GroupService groupService;

    @PostMapping
    public String createGroup(@ModelAttribute Group group) {

        Group savedGroup = groupService.saveGroup(group);

        return "redirect:/groups/" + savedGroup.getGroupId();
    }

    @PostMapping("/{id}/update")
    public String updateGroup(@PathVariable("id") int id, @ModelAttribute Group group) {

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

        return groupService.getGroupById(id).map(group -> {
                    model.addAttribute("group", group);
                    return "group/group";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteGroup(@PathVariable("id") int id) {

        groupService.deleteGroupById(id);

        return "redirect:/groups";
    }

}
