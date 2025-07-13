package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;

@Service
@AllArgsConstructor
public class GroupService {

    private GroupRepository groupRepository;

    private static final Logger logger = LoggerFactory.getLogger(GroupService.class);

    @Transactional(readOnly = true)
    public Group saveGroup(Group group) {

        Group savedGroup = groupRepository.save(group);

        logger.info("Group with id: {} was successfully saved", savedGroup.getGroupId());

        return savedGroup;
    }

    public List<Group> getAllGroups() {

        List<Group> groups = groupRepository.findAll();

        logger.info("{} groups were found", groups.size());

        return groups;
    }

    public Optional<Group> getGroupById(int id) {

        Optional<Group> group = groupRepository.findById(id);

        if (group.isPresent()) {
            logger.info("Group with id: {} was successfully found", id);
        } else {
            logger.warn("Group with id: {] not found", id);
        }

        return group;
    }

    public Optional<Group> getGroupByName(String name) {

        Optional<Group> group = groupRepository.findByGroupName(name);

        if (group.isPresent()) {
            logger.info("Group with id: {} was successfully found by name: {}", group.get().getGroupId(), name);
        } else {
            logger.warn("Group with name: {] not found", name);
        }

        return group;
    }

    @Transactional(readOnly = true)
    public Group updateGroup(int id, Group groupDetails) {

        Optional<Group> optionalGroup = groupRepository.findById(id);

        if (optionalGroup.isEmpty()) {
            logger.error("Group with id: {} not found", id);
            throw new RuntimeException("Group with id: " + id + " not found");
        }

        Group group = optionalGroup.get();

        logger.info("Group with id: {} was successfully found to update", group.getGroupId());

        group.setGroupName(groupDetails.getGroupName());
        group.setFaculty(groupDetails.getFaculty());

        Group savedGroup = groupRepository.save(group);

        logger.info("Group with id: {} was successfully updated", savedGroup.getGroupId());

        return savedGroup;
    }

    @Transactional(readOnly = true)
    public void deleteGroupById(int id) {
        if (!groupRepository.existsById(id)) {
            logger.error("Group with id: {} not found", id);
            throw new RuntimeException("Group with id: " + id + " not found");
        }

        groupRepository.deleteById(id);
        logger.info("Group with id: {} was successfully deleted", id);
    }

}
