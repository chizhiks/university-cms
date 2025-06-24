package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.*;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.repository.PersonRepository;

@Service
@AllArgsConstructor
public class PersonService {

	private PersonRepository personRepository;

	public Person savePerson(Person person) {
		if (personRepository.existsByEmail(person.getEmail())) {
			throw new RuntimeException("Person with email " + person.getEmail() + "");
		}
		return personRepository.save(person);
	}

	public List<Person> getAllPersons() {
		return personRepository.findAll();
	}

	public Person getPersonById(Long id) {
		return personRepository.findById(id).orElse(null);
	}

	public Person getPersonByEmail(String email) {
		return personRepository.findByEmail(email).get();
	}

	public Person updatePerson(Long id, Person personDetails) {
		Person person = personRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Person with id: " + id + " not found"));

		person.setFirstName(personDetails.getFirstName());
		person.setLastName(personDetails.getLastName());
		person.setEmail(personDetails.getEmail());
		person.setPassword(personDetails.getPassword());

		return personRepository.save(person);
	}

	public void deletePersonById(Long id) {
		if (!personRepository.existsById(id)) {
			throw new RuntimeException("Person with id: " + id + " not found");
		}
		personRepository.deleteById(id);
	}

}
