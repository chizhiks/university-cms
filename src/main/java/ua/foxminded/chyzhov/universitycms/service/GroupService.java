package ua.foxminded.chyzhov.universitycms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import ua.foxminded.chyzhov.universitycms.entity.Group;
import ua.foxminded.chyzhov.universitycms.repository.GroupRepository;

@Service
@AllArgsConstructor
public class GroupService {

	private GroupRepository groupRepository;

	public Group saveGroup(Group group) {
		return groupRepository.save(group);
	}

	public List<Group> getAllGroups() {
		return groupRepository.findAll();
	}

	public Optional<Group> getGroupById(int id) {
		return groupRepository.findById(id);
	}

	public Optional<Group> getGroupByName(String name) {
		return groupRepository.findByGroupName(name);
	}

	public Group updateGroup(int id, Group groupDetails) {
		Group group = groupRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Group with id: " + id + " not found"));

		group.setGroupName(groupDetails.getGroupName());
		group.setFaculty(groupDetails.getFaculty());

		return groupRepository.save(group);
	}

	public void groupDelete(int id) {
		if (!groupRepository.existsById(id)) {
			throw new RuntimeException("Group with id: " + id + " not found");
		}

		groupRepository.deleteById(id);
	}

}
