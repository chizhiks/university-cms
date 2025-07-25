package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.service.UserService;

@Controller
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {

    private UserService userService;

    @PostMapping
    public String createUser(@ModelAttribute User user) {

        User savedUser = userService.saveUser(user);

        return "redirect:/api/users/" + savedUser.getId();
    }

    @PutMapping("/{id}")
    public String updateUser(@PathVariable("id") Long id, @ModelAttribute User user) {

        String redirectUrl = userService.updateUser(id, user);

        return "redirect:" + redirectUrl;
    }

    @GetMapping
    public String getAllUsers(Model model) {

        model.addAttribute("users", userService.getAllUsers());

        return "user/users";
    }

    @GetMapping("/{id}")
    public String getUserById(@PathVariable("id") Long id, Model model) {

        return userService.getUserById(id).map(user -> {
                    model.addAttribute("user", user);
                    return "user/user";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable("id") Long id) {

        userService.deleteUserById(id);

        return "redirect:/api/users";
    }

    @GetMapping("/new")
    public String getCreateUserForm(Model model) {
        model.addAttribute("user", new User());
        return "user/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditUserForm(@PathVariable("id") Long id, Model model) {
        return userService.getUserById(id).map(user -> {
                    model.addAttribute("user", user);
                    return "user/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteUserForm(@PathVariable("id") Long id, Model model) {
        return userService.getUserById(id).map(user -> {
                    model.addAttribute("user", user);
                    return "user/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
