package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.service.PersonService;

@Controller
@RequestMapping("/api/persons")
@AllArgsConstructor
public class PersonController {

    private PersonService personService;

    @PostMapping
    public String createPerson(@ModelAttribute Person person) {

        Person savedPerson = personService.savePerson(person);

        return "redirect:/persons/" + savedPerson.getId();
    }

    @PostMapping("/{id}/update")
    public String updatePerson(@PathVariable("id") Long id, @ModelAttribute Person person) {

        personService.updatePerson(id, person);

        return "redirect:/persons/{id}";
    }

    @GetMapping
    public String getAllPersons(Model model) {

        model.addAttribute("persons", personService.getAllPersons());

        return "person/persons";
    }

    @GetMapping("/{id}")
    public String getPersonById(@PathVariable("id") Long id, Model model) {

        return personService.getPersonById(id).map(person -> {
                    model.addAttribute("person", person);
                    return "person/person";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deletePerson(@PathVariable("id") Long id) {

        personService.deletePersonById(id);

        return "redirect:/persons";
    }

}
