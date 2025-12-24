package com.splitwise.expense_sharing_app.service;

import com.splitwise.expense_sharing_app.dto.CreateGroupRequest;
import com.splitwise.expense_sharing_app.exception.ResourceNotFoundException;
import com.splitwise.expense_sharing_app.model.Group;
import com.splitwise.expense_sharing_app.model.User;
import com.splitwise.expense_sharing_app.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserService userService;

    @Transactional
    public Group createGroup(CreateGroupRequest request) {
        List<User> members = userService.getUsersByIds(request.getMemberUserIds());

        Group group = Group.builder()
                .name(request.getName())
                .members(members)
                .createdBy(request.getCreatedBy())
                .build();

        return groupRepository.save(group);
    }

    public Group getGroupById(String groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + groupId));
    }

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    @Transactional
    public Group addMemberToGroup(String groupId, String userId) {
        Group group = getGroupById(groupId);
        User user = userService.getUserById(userId);

        if (!group.getMembers().contains(user)) {
            group.getMembers().add(user);
            groupRepository.save(group);
        }

        return group;
    }
}
