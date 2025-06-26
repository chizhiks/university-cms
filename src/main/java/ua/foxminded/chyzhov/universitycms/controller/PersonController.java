package ua.foxminded.chyzhov.universitycms.controller;

import java.util.Optional;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.service.PersonService;

@RestController
@RequestMapping("/api/persons")
@AllArgsConstructor
public class PersonController {

	private PersonService personService;

	@PostMapping
	public Person createPerson(@RequestBody Person person) {
		return personService.savePerson(person);
	}

	@GetMapping
	public Iterable<Person> getAllPersons() {
		return personService.getAllPersons();
	}

	@GetMapping("/{id}")
	public Optional<Person> getPersonById(@PathVariable Long id) {
		return personService.getPersonById(id);
	}

	@DeleteMapping("/{id}")
	public void deletePerson(@PathVariable Long id) {
		personService.deletePersonById(id);
	}

}
