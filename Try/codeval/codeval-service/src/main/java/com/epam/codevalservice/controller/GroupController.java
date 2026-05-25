package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.GroupDto;
import com.epam.codevalservice.dto.GroupMemberDto;
import com.epam.codevalservice.dto.GroupStatsDto;
import com.epam.codevalservice.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/groups")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Group Management", description = "Admin endpoints for group lifecycle and membership management")
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @Operation(
            summary = "Create a new group",
            description = "Creates a new user group with a unique name and optional description")
    @ApiResponse(responseCode = "201", description = "Group created successfully",
            content = @Content(schema = @Schema(implementation = GroupDto.class)))
    @ApiResponse(responseCode = "400", description = "Validation failure")
    @ApiResponse(responseCode = "409", description = "Group name already exists")
    public ResponseEntity<GroupDto> createGroup(@Valid @RequestBody GroupDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(groupService.createGroup(request));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get group by ID",
            description = "Returns a group definition by its unique identifier")
    @ApiResponse(responseCode = "200", description = "Group found",
            content = @Content(schema = @Schema(implementation = GroupDto.class)))
    @ApiResponse(responseCode = "404", description = "Group not found")
    public ResponseEntity<GroupDto> getGroupById(
            @Parameter(description = "Group ID", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    @GetMapping
    @Operation(
            summary = "List or search groups",
            description = "Returns all groups. Optionally filter by name (exact) or by userId (groups a user belongs to)")
    @ApiResponse(responseCode = "200", description = "List returned successfully")
    public ResponseEntity<List<GroupDto>> getGroups(
            @Parameter(description = "Filter by exact group name")
            @RequestParam(required = false) String name,
            @Parameter(description = "Filter by user ID — returns groups the user belongs to")
            @RequestParam(required = false) Long userId) {

        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(List.of(groupService.getGroupByName(name)));
        }
        if (userId != null) {
            return ResponseEntity.ok(groupService.getGroupsByUserId(userId));
        }
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a group",
            description = "Updates the name and/or description of an existing group")
    @ApiResponse(responseCode = "200", description = "Group updated",
            content = @Content(schema = @Schema(implementation = GroupDto.class)))
    @ApiResponse(responseCode = "400", description = "Validation failure")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @ApiResponse(responseCode = "409", description = "Group name conflict")
    public ResponseEntity<GroupDto> updateGroup(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id,
            @Valid @RequestBody GroupDto request) {
        return ResponseEntity.ok(groupService.updateGroup(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a group",
            description = "Permanently deletes a group and all its membership records")
    @ApiResponse(responseCode = "204", description = "Group deleted successfully")
    @ApiResponse(responseCode = "404", description = "Group not found")
    public ResponseEntity<Void> deleteGroup(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members")
    @Operation(
            summary = "Add a user to a group",
            description = "Adds a user (by userId) to the specified group")
    @ApiResponse(responseCode = "201", description = "Member added successfully",
            content = @Content(schema = @Schema(implementation = GroupMemberDto.class)))
    @ApiResponse(responseCode = "400", description = "User is already a member")
    @ApiResponse(responseCode = "404", description = "Group or user not found")
    public ResponseEntity<GroupMemberDto> addMember(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id,
            @Parameter(description = "User ID to add", required = true)
            @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(groupService.addMember(id, userId));
    }

    @DeleteMapping("/{id}/members/{userId}")
    @Operation(
            summary = "Remove a user from a group",
            description = "Removes the membership record for the specified user in the group")
    @ApiResponse(responseCode = "204", description = "Member removed successfully")
    @ApiResponse(responseCode = "404", description = "Membership not found")
    public ResponseEntity<Void> removeMember(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id,
            @Parameter(description = "User ID to remove", required = true) @PathVariable Long userId) {
        groupService.removeMember(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    @Operation(
            summary = "List group members",
            description = "Returns all users that are members of the specified group")
    @ApiResponse(responseCode = "200", description = "Members listed successfully")
    @ApiResponse(responseCode = "404", description = "Group not found")
    public ResponseEntity<List<GroupMemberDto>> getGroupMembers(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(groupService.getGroupMembers(id));
    }

    @GetMapping("/{id}/stats")
    @Operation(
            summary = "Get group statistics",
            description = "Returns membership statistics for the specified group")
    @ApiResponse(responseCode = "200", description = "Statistics retrieved",
            content = @Content(schema = @Schema(implementation = GroupStatsDto.class)))
    @ApiResponse(responseCode = "404", description = "Group not found")
    public ResponseEntity<GroupStatsDto> getGroupStats(
            @Parameter(description = "Group ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(groupService.getGroupStats(id));
    }
}

