package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Group;
import com.epam.codevalservice.model.UserGroup;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class GroupRepositoryTest {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserGroupRepository userGroupRepository;

    @Autowired
    private EntityManager entityManager;

    // ─── GroupRepository ──────────────────────────────────────────────────────

    @Test
    void saveGroup_validData_persistsWithTimestamps() {
        Group saved = groupRepository.saveAndFlush(newGroup("Team Alpha", "Alpha desc"));

        assertNotNull(saved.getId());
        assertEquals("Team Alpha", saved.getName());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void findByName_existingName_returnsGroup() {
        groupRepository.saveAndFlush(newGroup("Team Beta", null));

        Optional<Group> found = groupRepository.findByName("Team Beta");

        assertTrue(found.isPresent());
        assertEquals("Team Beta", found.get().getName());
    }

    @Test
    void findByName_unknownName_returnsEmpty() {
        Optional<Group> found = groupRepository.findByName("NonExistent");

        assertFalse(found.isPresent());
    }

    @Test
    void existsByName_existingName_returnsTrue() {
        groupRepository.saveAndFlush(newGroup("Unique Group", null));

        assertTrue(groupRepository.existsByName("Unique Group"));
    }

    @Test
    void existsByName_unknownName_returnsFalse() {
        assertFalse(groupRepository.existsByName("Ghost Group"));
    }

    @Test
    void saveGroup_duplicateName_throwsConstraintViolation() {
        groupRepository.saveAndFlush(newGroup("DupName", null));

        // S5778: only the single repository call should be inside the lambda
        Group duplicate = newGroup("DupName", null);
        assertThrows(DataIntegrityViolationException.class,
                () -> groupRepository.saveAndFlush(duplicate));
    }

    @Test
    void findByNameContainingIgnoreCase_partialMatch_returnsList() {
        groupRepository.saveAndFlush(newGroup("Frontend Team", null));
        groupRepository.saveAndFlush(newGroup("Backend Team", null));
        groupRepository.saveAndFlush(newGroup("QA Group", null));

        List<Group> result = groupRepository.findByNameContainingIgnoreCase("team");

        assertEquals(2, result.size());
    }

    @Test
    void deleteGroup_cascadesToUserGroups() {
        Group group = groupRepository.saveAndFlush(newGroup("CascadeGroup", null));
        Long groupId = group.getId();
        UserGroup ug = new UserGroup();
        ug.setGroup(group);
        ug.setUserId(100L);
        userGroupRepository.saveAndFlush(ug);

        // Clear the persistence context so the reload picks up fresh state with userGroups
        entityManager.clear();

        Group freshGroup = groupRepository.findById(groupId).orElseThrow();
        groupRepository.delete(freshGroup);
        groupRepository.flush();
        entityManager.clear();

        List<UserGroup> remaining = userGroupRepository.findByGroupId(groupId);
        assertTrue(remaining.isEmpty());
    }

    // ─── UserGroupRepository ──────────────────────────────────────────────────

    @Test
    void saveUserGroup_validData_persistsWithJoinedAt() {
        Group group = groupRepository.saveAndFlush(newGroup("MemberGroup", null));
        UserGroup ug = new UserGroup();
        ug.setGroup(group);
        ug.setUserId(42L);

        UserGroup saved = userGroupRepository.saveAndFlush(ug);

        assertNotNull(saved.getId());
        assertEquals(42L, saved.getUserId());
        assertNotNull(saved.getJoinedAt());
    }

    @Test
    void findByGroupId_existingGroupWithMembers_returnsList() {
        Group group = groupRepository.saveAndFlush(newGroup("GroupLookup", null));
        UserGroup ug1 = userGroup(group, 10L);
        UserGroup ug2 = userGroup(group, 11L);
        userGroupRepository.saveAndFlush(ug1);
        userGroupRepository.saveAndFlush(ug2);

        List<UserGroup> result = userGroupRepository.findByGroupId(group.getId());

        assertEquals(2, result.size());
    }

    @Test
    void findByUserId_existingUserInMultipleGroups_returnsList() {
        Group g1 = groupRepository.saveAndFlush(newGroup("G1ForUser", null));
        Group g2 = groupRepository.saveAndFlush(newGroup("G2ForUser", null));
        userGroupRepository.saveAndFlush(userGroup(g1, 20L));
        userGroupRepository.saveAndFlush(userGroup(g2, 20L));

        List<UserGroup> result = userGroupRepository.findByUserId(20L);

        assertEquals(2, result.size());
    }

    @Test
    void existsByGroupIdAndUserId_existingMembership_returnsTrue() {
        Group group = groupRepository.saveAndFlush(newGroup("ExistsCheck", null));
        userGroupRepository.saveAndFlush(userGroup(group, 30L));

        assertTrue(userGroupRepository.existsByGroupIdAndUserId(group.getId(), 30L));
    }

    @Test
    void existsByGroupIdAndUserId_noMembership_returnsFalse() {
        Group group = groupRepository.saveAndFlush(newGroup("NotExists", null));

        assertFalse(userGroupRepository.existsByGroupIdAndUserId(group.getId(), 999L));
    }

    @Test
    void deleteByGroupIdAndUserId_existingMembership_removes() {
        Group group = groupRepository.saveAndFlush(newGroup("DeleteMember", null));
        userGroupRepository.saveAndFlush(userGroup(group, 40L));
        userGroupRepository.saveAndFlush(userGroup(group, 41L));

        userGroupRepository.deleteByGroupIdAndUserId(group.getId(), 40L);

        List<UserGroup> remaining = userGroupRepository.findByGroupId(group.getId());
        assertEquals(1, remaining.size());
        assertEquals(41L, remaining.get(0).getUserId());
    }

    @Test
    void saveUserGroup_duplicateMembership_throwsConstraintViolation() {
        Group group = groupRepository.saveAndFlush(newGroup("DupMember", null));
        userGroupRepository.saveAndFlush(userGroup(group, 50L));

        // S5778: only the single repository call should be inside the lambda
        UserGroup duplicateUg = userGroup(group, 50L);
        assertThrows(DataIntegrityViolationException.class,
                () -> userGroupRepository.saveAndFlush(duplicateUg));
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private Group newGroup(String name, String description) {
        Group g = new Group();
        g.setName(name);
        g.setDescription(description);
        return g;
    }

    private UserGroup userGroup(Group group, Long userId) {
        UserGroup ug = new UserGroup();
        ug.setGroup(group);
        ug.setUserId(userId);
        return ug;
    }
}

