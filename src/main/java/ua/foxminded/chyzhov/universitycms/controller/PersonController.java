package ua.foxminded.chyzhov.universitycms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.service.PersonService;

@Controller
@RequestMapping("/api/persons")
@AllArgsConstructor
public class PersonController {

    private PersonService personService;

    @PostMapping
    public String createPerson(@RequestBody Person person) {

        personService.savePerson(person);

        return "redirect:/persons/";
    }

    @PostMapping("/{id}/update")
    public String updatePerson(@PathVariable Long id, @RequestBody Person person) {

        personService.updatePerson(id, person);

        return "redirect:/persons/{id}";
    }

    @GetMapping
    public String getAllPersons(Model model) {

        model.addAttribute("persons", personService.getAllPersons());

        return "person/persons";
    }

    @GetMapping("/{id}")
    public String getPersonById(@PathVariable Long id, Model model) {

        model.addAttribute("person", personService.getPersonById(id));

        return "person/person";
    }

    @DeleteMapping("/{id}")
    public void deletePerson(@PathVariable Long id) {

        personService.deletePersonById(id);
    }

}
