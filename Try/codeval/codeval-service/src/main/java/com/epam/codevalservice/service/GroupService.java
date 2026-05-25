package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.GroupDto;
import com.epam.codevalservice.dto.GroupMemberDto;
import com.epam.codevalservice.dto.GroupStatsDto;

import java.util.List;

/**
 * Service interface for group lifecycle management and membership lookups.
 * All operations are admin-scoped; authorization is enforced at the controller layer.
 */
public interface GroupService {

    /**
     * Creates a new group with the given name and optional description.
     *
     * @param request DTO containing group name and description
     * @return persisted GroupDto with generated id and timestamps
     */
    GroupDto createGroup(GroupDto request);

    /**
     * Retrieves a group by its unique identifier.
     *
     * @param id group primary key
     * @return GroupDto for the found group
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group does not exist
     */
    GroupDto getGroupById(Long id);

    /**
     * Retrieves a group by its unique name.
     *
     * @param name exact group name (case-sensitive)
     * @return GroupDto for the found group
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if no group with that name exists
     */
    GroupDto getGroupByName(String name);

    /**
     * Returns all groups in the system.
     *
     * @return list of all GroupDtos; empty list if none exist
     */
    List<GroupDto> getAllGroups();

    /**
     * Updates the name and/or description of an existing group.
     *
     * @param id      group primary key
     * @param request DTO with new field values
     * @return updated GroupDto
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group does not exist
     */
    GroupDto updateGroup(Long id, GroupDto request);

    /**
     * Deletes a group and all its membership records.
     *
     * @param id group primary key
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group does not exist
     */
    void deleteGroup(Long id);

    /**
     * Adds a user to a group.
     *
     * @param groupId target group id
     * @param userId  user to add
     * @return GroupMemberDto representing the new membership
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group or user does not exist
     * @throws IllegalArgumentException if the user is already a member of the group
     */
    GroupMemberDto addMember(Long groupId, Long userId);

    /**
     * Removes a user from a group.
     *
     * @param groupId target group id
     * @param userId  user to remove
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if membership does not exist
     */
    void removeMember(Long groupId, Long userId);

    /**
     * Returns all members of a group with their email and join timestamp.
     *
     * @param groupId target group id
     * @return list of GroupMemberDto; empty if group has no members
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group does not exist
     */
    List<GroupMemberDto> getGroupMembers(Long groupId);

    /**
     * Returns all groups that a given user belongs to.
     *
     * @param userId user primary key
     * @return list of GroupDtos; empty if user is not in any group
     */
    List<GroupDto> getGroupsByUserId(Long userId);

    /**
     * Returns membership statistics for a group.
     *
     * @param groupId target group id
     * @return GroupStatsDto with member count
     * @throws com.epam.codevalservice.exception.ResourceNotFoundException if group does not exist
     */
    GroupStatsDto getGroupStats(Long groupId);
}

