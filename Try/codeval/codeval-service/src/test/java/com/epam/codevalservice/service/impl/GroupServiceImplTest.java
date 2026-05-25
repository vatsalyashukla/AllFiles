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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private UserGroupRepository userGroupRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GroupMapper groupMapper;

    @InjectMocks
    private GroupServiceImpl groupService;

    // ─── createGroup ──────────────────────────────────────────────────────────

    @Test
    void createGroup_validRequest_returnsSavedDto() {
        GroupDto request = groupDto(null, "Backend Team");
        Group entity = group(null, "Backend Team");
        Group saved = group(1L, "Backend Team");
        GroupDto expected = groupDto(1L, "Backend Team");

        when(groupMapper.toEntity(request)).thenReturn(entity);
        when(groupRepository.save(entity)).thenReturn(saved);
        when(groupMapper.toDto(saved)).thenReturn(expected);

        GroupDto result = groupService.createGroup(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Backend Team", result.getName());
        verify(groupRepository).save(entity);
    }

    // ─── getGroupById ─────────────────────────────────────────────────────────

    @Test
    void getGroupById_existingId_returnsDto() {
        Group group = group(1L, "QA Team");
        GroupDto dto = groupDto(1L, "QA Team");

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(groupMapper.toDto(group)).thenReturn(dto);

        GroupDto result = groupService.getGroupById(1L);

        assertEquals("QA Team", result.getName());
    }

    @Test
    void getGroupById_nonExistingId_throwsResourceNotFoundException() {
        when(groupRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.getGroupById(99L));

        verify(groupMapper, never()).toDto(any());
    }

    // ─── getGroupByName ───────────────────────────────────────────────────────

    @Test
    void getGroupByName_existingName_returnsDto() {
        Group group = group(2L, "DevOps");
        GroupDto dto = groupDto(2L, "DevOps");

        when(groupRepository.findByName("DevOps")).thenReturn(Optional.of(group));
        when(groupMapper.toDto(group)).thenReturn(dto);

        GroupDto result = groupService.getGroupByName("DevOps");

        assertEquals("DevOps", result.getName());
    }

    @Test
    void getGroupByName_unknownName_throwsResourceNotFoundException() {
        when(groupRepository.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.getGroupByName("Unknown"));
    }

    // ─── getAllGroups ─────────────────────────────────────────────────────────

    @Test
    void getAllGroups_returnsAllGroupDtos() {
        List<Group> groups = List.of(group(1L, "Alpha"), group(2L, "Beta"));
        when(groupRepository.findAll()).thenReturn(groups);
        when(groupMapper.toDto(groups.get(0))).thenReturn(groupDto(1L, "Alpha"));
        when(groupMapper.toDto(groups.get(1))).thenReturn(groupDto(2L, "Beta"));

        List<GroupDto> result = groupService.getAllGroups();

        assertEquals(2, result.size());
        assertEquals("Alpha", result.get(0).getName());
        assertEquals("Beta", result.get(1).getName());
    }

    @Test
    void getAllGroups_noGroups_returnsEmptyList() {
        when(groupRepository.findAll()).thenReturn(List.of());

        List<GroupDto> result = groupService.getAllGroups();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ─── updateGroup ───────────────────────────────────────────────────────────

    @Test
    void updateGroup_existingId_returnsUpdatedDto() {
        Group existing = group(1L, "Old Name");
        Group updated = group(1L, "New Name");
        GroupDto request = groupDto(null, "New Name");
        GroupDto expected = groupDto(1L, "New Name");

        when(groupRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(groupRepository.save(existing)).thenReturn(updated);
        when(groupMapper.toDto(updated)).thenReturn(expected);

        GroupDto result = groupService.updateGroup(1L, request);

        assertEquals("New Name", result.getName());
        verify(groupMapper).updateEntity(request, existing);
    }

    @Test
    void updateGroup_nonExistingId_throwsResourceNotFoundException() {
        when(groupRepository.findById(55L)).thenReturn(Optional.empty());

        GroupDto dto = groupDto(null, "X");
        assertThrows(ResourceNotFoundException.class,
                () -> groupService.updateGroup(55L, dto));

        verify(groupRepository, never()).save(any());
    }

    // ─── deleteGroup ───────────────────────────────────────────────────────────

    @Test
    void deleteGroup_existingId_deletesEntity() {
        Group group = group(1L, "ToDelete");
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        groupService.deleteGroup(1L);

        verify(groupRepository).delete(group);
    }

    @Test
    void deleteGroup_nonExistingId_throwsResourceNotFoundException() {
        when(groupRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.deleteGroup(77L));

        verify(groupRepository, never()).delete(any(Group.class));
    }

    // ─── addMember ─────────────────────────────────────────────────────────────

    @Test
    void addMember_validGroupAndUser_returnsMemberDto() {
        Group grp = group(1L, "Devs");
        User user = user("dev@epam.com");
        UserGroup savedUg = userGroup(1L, grp, 10L);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(grp));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userGroupRepository.existsByGroupIdAndUserId(1L, 10L)).thenReturn(false);
        when(userGroupRepository.save(any(UserGroup.class))).thenReturn(savedUg);

        GroupMemberDto result = groupService.addMember(1L, 10L);

        assertNotNull(result);
        assertEquals(10L, result.getUserId());
        assertEquals("dev@epam.com", result.getEmail());
    }

    @Test
    void addMember_groupNotFound_throwsResourceNotFoundException() {
        when(groupRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.addMember(99L, 1L));
    }

    @Test
    void addMember_userNotFound_throwsResourceNotFoundException() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group(1L, "G")));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.addMember(1L, 99L));
    }

    @Test
    void addMember_alreadyMember_throwsIllegalArgumentException() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group(1L, "G")));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user("u@epam.com")));
        when(userGroupRepository.existsByGroupIdAndUserId(1L, 10L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> groupService.addMember(1L, 10L));
    }

    // ─── removeMember ─────────────────────────────────────────────────────────

    @Test
    void removeMember_existingMembership_deletesCalled() {
        when(userGroupRepository.existsByGroupIdAndUserId(1L, 10L)).thenReturn(true);

        groupService.removeMember(1L, 10L);

        verify(userGroupRepository).deleteByGroupIdAndUserId(1L, 10L);
    }

    @Test
    void removeMember_noMembership_throwsResourceNotFoundException() {
        when(userGroupRepository.existsByGroupIdAndUserId(1L, 99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.removeMember(1L, 99L));

        verify(userGroupRepository, never()).deleteByGroupIdAndUserId(any(), any());
    }

    // ─── getGroupMembers ──────────────────────────────────────────────────────

    @Test
    void getGroupMembers_existingGroup_returnsMemberList() {
        Group grp = group(1L, "Alpha");
        // Use spy so getId() returns a non-null Long (User has no setId)
        User spyUser = spy(new User());
        doReturn(5L).when(spyUser).getId();
        spyUser.setEmail("a@epam.com");
        UserGroup ug = userGroup(1L, grp, 5L);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(grp));
        when(userGroupRepository.findByGroupId(1L)).thenReturn(List.of(ug));
        when(userRepository.findAllById(anyList())).thenReturn(List.of(spyUser));

        List<GroupMemberDto> result = groupService.getGroupMembers(1L);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getUserId());
        assertEquals("a@epam.com", result.get(0).getEmail());
    }

    @Test
    void getGroupMembers_groupNotFound_throwsResourceNotFoundException() {
        when(groupRepository.findById(88L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.getGroupMembers(88L));
    }

    @Test
    void getGroupMembers_emptyGroup_returnsEmptyList() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group(1L, "Empty")));
        when(userGroupRepository.findByGroupId(1L)).thenReturn(List.of());

        List<GroupMemberDto> result = groupService.getGroupMembers(1L);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ─── getGroupsByUserId ────────────────────────────────────────────────────

    @Test
    void getGroupsByUserId_userInGroups_returnsList() {
        Group grp1 = group(1L, "G1");
        Group grp2 = group(2L, "G2");
        UserGroup ug1 = userGroup(1L, grp1, 7L);
        UserGroup ug2 = userGroup(2L, grp2, 7L);

        when(userGroupRepository.findByUserId(7L)).thenReturn(List.of(ug1, ug2));
        when(groupMapper.toDto(grp1)).thenReturn(groupDto(1L, "G1"));
        when(groupMapper.toDto(grp2)).thenReturn(groupDto(2L, "G2"));

        List<GroupDto> result = groupService.getGroupsByUserId(7L);

        assertEquals(2, result.size());
    }

    @Test
    void getGroupsByUserId_userInNoGroups_returnsEmptyList() {
        when(userGroupRepository.findByUserId(99L)).thenReturn(List.of());

        List<GroupDto> result = groupService.getGroupsByUserId(99L);

        assertEquals(0, result.size());
    }

    // ─── getGroupStats ────────────────────────────────────────────────────────

    @Test
    void getGroupStats_existingGroup_returnsStats() {
        Group grp = group(1L, "Stats Group");
        UserGroup ug1 = userGroup(1L, grp, 1L);
        UserGroup ug2 = userGroup(2L, grp, 2L);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(grp));
        when(userGroupRepository.findByGroupId(1L)).thenReturn(List.of(ug1, ug2));

        GroupStatsDto result = groupService.getGroupStats(1L);

        assertEquals(1L, result.getGroupId());
        assertEquals("Stats Group", result.getGroupName());
        assertEquals(2L, result.getMemberCount());
    }

    @Test
    void getGroupStats_groupNotFound_throwsResourceNotFoundException() {
        when(groupRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> groupService.getGroupStats(7L));
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private GroupDto groupDto(Long id, String name) {
        return GroupDto.builder().id(id).name(name).description("desc").build();
    }

    private Group group(Long id, String name) {
        Group g = new Group();
        g.setId(id);
        g.setName(name);
        g.setDescription("desc");
        g.setCreatedAt(LocalDateTime.now());
        g.setUpdatedAt(LocalDateTime.now());
        return g;
    }

    private User user(String email) {
        User u = new User();
        u.setEmail(email);
        return u;
    }

    private UserGroup userGroup(Long id, Group grp, Long userId) {
        UserGroup ug = new UserGroup();
        ug.setId(id);
        ug.setGroup(grp);
        ug.setUserId(userId);
        ug.setJoinedAt(LocalDateTime.now());
        return ug;
    }
}


