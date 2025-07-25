package ua.foxminded.chyzhov.universitycms.service;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.*;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Role;
import ua.foxminded.chyzhov.universitycms.entity.Student;
import ua.foxminded.chyzhov.universitycms.entity.Teacher;
import ua.foxminded.chyzhov.universitycms.entity.User;
import ua.foxminded.chyzhov.universitycms.repository.StudentRepository;
import ua.foxminded.chyzhov.universitycms.repository.TeacherRepository;
import ua.foxminded.chyzhov.universitycms.repository.UserRepository;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleManagementService roleManagementService;

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Transactional
    public User saveUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            logger.error("User with email: {} already exists", user.getEmail());
            throw new RuntimeException("User with email: " + user.getEmail() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);

        logger.info("User with id: {} was successfully saved", savedUser.getId());

        return savedUser;
    }

    public List<User> getAllUsers() {

        List<User> users = userRepository.findAll();

        logger.info("{} users were found", users.size());

        return users;
    }

    public List<User> getFreeUsers() {

        List<User> allUsers = userRepository.findAll();
        List<Teacher> teachers = teacherRepository.findAll();
        List<Student> students = studentRepository.findAll();

        Set<User> usedUsers = new HashSet<>();

        teachers.forEach(teacher -> usedUsers.add(teacher.getUser()));
        students.forEach(student -> usedUsers.add(student.getUser()));

        List<User> freeUsers = allUsers.stream().filter(user -> !usedUsers.contains(user)).toList();

        logger.info("{} free users were found", freeUsers.size());

        return freeUsers;
    }

    public Optional<User> getUserById(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (user.isPresent()) {
            logger.info("User with id: {} was successfully found", id);
        } else {
            logger.warn("User with id: {} not found", id);
        }

        return user;
    }

    public Optional<User> getUserByEmail(String email) {

        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            logger.info("User with id: {} was successfully found by email: {}", user.get().getId(), email);
        } else {
            logger.warn("User with email: {} not found", email);
        }

        return user;
    }

    @Transactional
    public String updateUser(Long id, User userDetails) {

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isEmpty()) {
            logger.error("User with id: {} not found", id);
            throw new RuntimeException("User with id: " + id + " not found");
        }

        User user = optionalUser.get();

        logger.info("User with id: {} was successfully found to update", user.getId());

        Role oldRole = user.getRole();
        Role newRole = userDetails.getRole();

        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setEmail(userDetails.getEmail());
        user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        user.setRole(userDetails.getRole());

        User updatedUser = userRepository.save(user);

        logger.info("User with id: {} was successfully updated", updatedUser.getId());

        if (oldRole.equals(newRole)) {
            return "/api/users/" + updatedUser.getId();
        }

        return roleManagementService.handleRoleUpdate(user, oldRole, newRole);
    }

    @Transactional
    public void deleteUserById(Long id) {

        if (!userRepository.existsById(id)) {
            logger.error("User with id: {} not found", id);
            throw new RuntimeException("User with id: " + id + " not found");
        }

        userRepository.deleteById(id);

        logger.info("User with id: {} was successfully deleted", id);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Attempting to load user by username: {}", username);

        return userRepository.findByEmail(username).map(
                        user -> {
                            logger.info("User found: {}", user.getEmail());
                            return new org.springframework.security.core.userdetails.User(
                                    user.getEmail(),
                                    user.getPassword(),
                                    Collections.singleton(user.getRole())
                            );
                        })
                .orElseThrow(() -> {
                    logger.error("User with email: {} not found", username);
                    return new UsernameNotFoundException("User with email: " + username + " not found");
                });
    }
}
