package com.splitwise.expense_sharing_app.controller;

import com.splitwise.expense_sharing_app.dto.CreateGroupRequest;
import com.splitwise.expense_sharing_app.model.Group;
import com.splitwise.expense_sharing_app.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    public ResponseEntity<Group> createGroup(@Valid @RequestBody CreateGroupRequest request) {
        Group group = groupService.createGroup(request);
        return new ResponseEntity<>(group, HttpStatus.CREATED);
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<Group> getGroupById(@PathVariable String groupId) {
        Group group = groupService.getGroupById(groupId);
        return ResponseEntity.ok(group);
    }

    @GetMapping
    public ResponseEntity<List<Group>> getAllGroups() {
        List<Group> groups = groupService.getAllGroups();
        return ResponseEntity.ok(groups);
    }

    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Group> addMemberToGroup(
            @PathVariable String groupId,
            @PathVariable String userId) {
        Group group = groupService.addMemberToGroup(groupId, userId);
        return ResponseEntity.ok(group);
    }
}
