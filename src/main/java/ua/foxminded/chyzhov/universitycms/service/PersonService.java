package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.*;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Person;
import ua.foxminded.chyzhov.universitycms.repository.PersonRepository;

@Service
@AllArgsConstructor
public class PersonService {

    private PersonRepository personRepository;

    private static final Logger logger = LoggerFactory.getLogger(PersonService.class);

    @Transactional(readOnly = true)
    public Person savePerson(Person person) {

        if (personRepository.existsByEmail(person.getEmail())) {
            logger.error("Person with email: {} already exists", person.getEmail());
            throw new RuntimeException("Person with email: " + person.getEmail() + " already exists");
        }

        Person savedPerson = personRepository.save(person);

        logger.info("Person with id: {} was successfully saved", savedPerson.getId());

        return savedPerson;
    }

    public List<Person> getAllPersons() {

        List<Person> persons = personRepository.findAll();

        logger.info("{} persons were found", persons.size());

        return persons;
    }

    public Optional<Person> getPersonById(Long id) {

        Optional<Person> person = personRepository.findById(id);

        if (person.isPresent()) {
            logger.info("Person with id: {} was successfully found", id);
        } else {
            logger.warn("Person with id: {] not found", id);
        }

        return person;
    }

    public Optional<Person> getPersonByEmail(String email) {

        Optional<Person> person = personRepository.findByEmail(email);

        if (person.isPresent()) {
            logger.info("Person with id: {} was successfully found by email: ", person.get().getId(), email);
        } else {
            logger.warn("Person with email: {] not found", email);
        }

        return person;
    }

    @Transactional(readOnly = true)
    public Person updatePerson(Long id, Person personDetails) {

        Optional<Person> optionalPerson = personRepository.findById(id);

        if (optionalPerson.isEmpty()) {
            logger.error("Person with id: {} not found", id);
            throw new RuntimeException("Person with id: " + id + " not found");
        }

        Person person = optionalPerson.get();

        logger.info("Person with id: {} was successfully found to update", person.getId());

        person.setFirstName(personDetails.getFirstName());
        person.setLastName(personDetails.getLastName());
        person.setEmail(personDetails.getEmail());
        person.setPassword(personDetails.getPassword());

        Person updatedPerson = personRepository.save(person);

        logger.info("Person with id: {} was successfully updated", updatedPerson.getId());

        return updatedPerson;
    }

    @Transactional(readOnly = true)
    public void deletePersonById(Long id) {

        if (!personRepository.existsById(id)) {
            logger.error("Person with id: {} not found", id);
            throw new RuntimeException("Person with id: " + id + " not found");
        }

        personRepository.deleteById(id);

        logger.info("Person with id: {} was successfully deleted", id);
    }

}
