package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.GroupDto;
import com.epam.codevalservice.dto.GroupMemberDto;
import com.epam.codevalservice.dto.GroupStatsDto;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.mapper.GroupMapper;
import com.epam.codevalservice.model.Group;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserGroup;
import com.epam.codevalservice.repository.GroupRepository;
import com.epam.codevalservice.repository.UserGroupRepository;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupServiceImpl implements GroupService {

    private static final String GROUP_NOT_FOUND = "Group not found with id: ";
    private static final String GROUP_NOT_FOUND_NAME = "Group not found with name: ";

    private final GroupRepository groupRepository;
    private final UserGroupRepository userGroupRepository;
    private final UserRepository userRepository;
    private final GroupMapper groupMapper;

    @Override
    @Transactional
    public GroupDto createGroup(GroupDto request) {
        log.debug("Creating group with name: {}", request.getName());
        Group group = groupMapper.toEntity(request);
        Group saved = groupRepository.save(group);
        return groupMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupDto getGroupById(Long id) {
        Group group = findGroupOrThrow(id);
        return groupMapper.toDto(group);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupDto getGroupByName(String name) {
        Group group = groupRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND_NAME + name));
        return groupMapper.toDto(group);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(groupMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public GroupDto updateGroup(Long id, GroupDto request) {
        log.debug("Updating group id: {}", id);
        Group group = findGroupOrThrow(id);
        groupMapper.updateEntity(request, group);
        Group updated = groupRepository.save(group);
        return groupMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteGroup(Long id) {
        log.debug("Deleting group id: {}", id);
        Group group = findGroupOrThrow(id);
        groupRepository.delete(group);
    }

    @Override
    @Transactional
    public GroupMemberDto addMember(Long groupId, Long userId) {
        log.debug("Adding userId: {} to groupId: {}", userId, groupId);
        Group group = findGroupOrThrow(groupId);

        // Fetch user once — reuse instance for both validation and email resolution (M2 fix)
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (userGroupRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new IllegalArgumentException(
                    "User " + userId + " is already a member of group " + groupId);
        }

        UserGroup userGroup = UserGroup.builder()
                .group(group)
                .userId(userId)
                .build();
        UserGroup saved = userGroupRepository.save(userGroup);

        return GroupMemberDto.builder()
                .userId(saved.getUserId())
                .email(user.getEmail())
                .joinedAt(saved.getJoinedAt())
                .build();
    }

    @Override
    @Transactional
    public void removeMember(Long groupId, Long userId) {
        log.debug("Removing userId: {} from groupId: {}", userId, groupId);
        if (!userGroupRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new ResourceNotFoundException(
                    "Membership not found for userId: " + userId + " in groupId: " + groupId);
        }
        userGroupRepository.deleteByGroupIdAndUserId(groupId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupMemberDto> getGroupMembers(Long groupId) {
        findGroupOrThrow(groupId);
        List<UserGroup> members = userGroupRepository.findByGroupId(groupId);

        // Bulk-fetch all users in one query to avoid N+1 (M1 fix)
        List<Long> userIds = members.stream().map(UserGroup::getUserId).toList();
        Map<Long, String> emailByUserId = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getEmail));

        return members.stream()
                .map(ug -> GroupMemberDto.builder()
                        .userId(ug.getUserId())
                        .email(emailByUserId.get(ug.getUserId()))
                        .joinedAt(ug.getJoinedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> getGroupsByUserId(Long userId) {
        return userGroupRepository.findByUserId(userId).stream()
                .map(ug -> groupMapper.toDto(ug.getGroup()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GroupStatsDto getGroupStats(Long groupId) {
        Group group = findGroupOrThrow(groupId);
        long memberCount = userGroupRepository.findByGroupId(groupId).size();
        return GroupStatsDto.builder()
                .groupId(group.getId())
                .groupName(group.getName())
                .memberCount(memberCount)
                .build();
    }

    private Group findGroupOrThrow(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND + id));
    }
}





