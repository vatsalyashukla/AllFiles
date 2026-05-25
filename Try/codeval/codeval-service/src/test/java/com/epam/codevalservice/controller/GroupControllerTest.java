package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.GroupDto;
import com.epam.codevalservice.dto.GroupMemberDto;
import com.epam.codevalservice.dto.GroupStatsDto;
import com.epam.codevalservice.exception.GlobalExceptionHandler;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.service.GroupService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GroupControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Mock
    private GroupService groupService;

    @BeforeEach
    void setUp() {
        GroupController controller = new GroupController(groupService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setValidator(validator)
                .build();
    }

    // ─── POST /api/v1/admin/groups ────────────────────────────────────────────

    @Test
    void createGroup_validRequest_returns201WithBody() throws Exception {
        GroupDto request = groupDto(null, "Backend Team");
        GroupDto response = groupDto(1L, "Backend Team");

        when(groupService.createGroup(any(GroupDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/admin/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Backend Team"));
    }

    @Test
    void createGroup_blankName_returns400() throws Exception {
        GroupDto invalid = GroupDto.builder().name("").description("desc").build();

        mockMvc.perform(post("/api/v1/admin/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    // ─── GET /api/v1/admin/groups/{id} ───────────────────────────────────────

    @Test
    void getGroupById_existingId_returns200() throws Exception {
        when(groupService.getGroupById(1L)).thenReturn(groupDto(1L, "Alpha"));

        mockMvc.perform(get("/api/v1/admin/groups/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alpha"));
    }

    @Test
    void getGroupById_notFound_returns404() throws Exception {
        when(groupService.getGroupById(99L))
                .thenThrow(new ResourceNotFoundException("Group not found with id: 99"));

        mockMvc.perform(get("/api/v1/admin/groups/99"))
                .andExpect(status().isNotFound());
    }

    // ─── GET /api/v1/admin/groups (list / by name / by userId) ───────────────

    @Test
    void getGroups_noParams_returnsAllGroups() throws Exception {
        when(groupService.getAllGroups()).thenReturn(
                List.of(groupDto(1L, "G1"), groupDto(2L, "G2")));

        mockMvc.perform(get("/api/v1/admin/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getGroups_byName_returnsSingleGroup() throws Exception {
        when(groupService.getGroupByName("DevOps")).thenReturn(groupDto(3L, "DevOps"));

        mockMvc.perform(get("/api/v1/admin/groups").param("name", "DevOps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("DevOps"));
    }

    @Test
    void getGroups_byUserId_returnsUserGroups() throws Exception {
        when(groupService.getGroupsByUserId(7L)).thenReturn(
                List.of(groupDto(1L, "G1"), groupDto(2L, "G2")));

        mockMvc.perform(get("/api/v1/admin/groups").param("userId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ─── PUT /api/v1/admin/groups/{id} ───────────────────────────────────────

    @Test
    void updateGroup_validRequest_returns200() throws Exception {
        GroupDto request = groupDto(null, "Updated Name");
        GroupDto response = groupDto(1L, "Updated Name");

        when(groupService.updateGroup(eq(1L), any(GroupDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/admin/groups/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    void updateGroup_notFound_returns404() throws Exception {
        when(groupService.updateGroup(eq(99L), any(GroupDto.class)))
                .thenThrow(new ResourceNotFoundException("Group not found with id: 99"));

        mockMvc.perform(put("/api/v1/admin/groups/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(groupDto(null, "X"))))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /api/v1/admin/groups/{id} ────────────────────────────────────

    @Test
    void deleteGroup_existingId_returns204() throws Exception {
        doNothing().when(groupService).deleteGroup(1L);

        mockMvc.perform(delete("/api/v1/admin/groups/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteGroup_notFound_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Group not found with id: 99"))
                .when(groupService).deleteGroup(99L);

        mockMvc.perform(delete("/api/v1/admin/groups/99"))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/v1/admin/groups/{id}/members ──────────────────────────────

    @Test
    void addMember_validGroupAndUser_returns201() throws Exception {
        GroupMemberDto memberDto = GroupMemberDto.builder()
                .userId(10L)
                .email("user@epam.com")
                .joinedAt(LocalDateTime.now())
                .build();

        when(groupService.addMember(1L, 10L)).thenReturn(memberDto);

        mockMvc.perform(post("/api/v1/admin/groups/1/members")
                        .param("userId", "10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.email").value("user@epam.com"));
    }

    @Test
    void addMember_groupNotFound_returns404() throws Exception {
        when(groupService.addMember(99L, 1L))
                .thenThrow(new ResourceNotFoundException("Group not found with id: 99"));

        mockMvc.perform(post("/api/v1/admin/groups/99/members")
                        .param("userId", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addMember_alreadyMember_returns400() throws Exception {
        when(groupService.addMember(1L, 10L))
                .thenThrow(new IllegalArgumentException("User 10 is already a member of group 1"));

        mockMvc.perform(post("/api/v1/admin/groups/1/members")
                        .param("userId", "10"))
                .andExpect(status().isBadRequest());
    }

    // ─── DELETE /api/v1/admin/groups/{id}/members/{userId} ───────────────────

    @Test
    void removeMember_existingMembership_returns204() throws Exception {
        doNothing().when(groupService).removeMember(1L, 10L);

        mockMvc.perform(delete("/api/v1/admin/groups/1/members/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeMember_notFound_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Membership not found"))
                .when(groupService).removeMember(1L, 99L);

        mockMvc.perform(delete("/api/v1/admin/groups/1/members/99"))
                .andExpect(status().isNotFound());
    }

    // ─── GET /api/v1/admin/groups/{id}/members ───────────────────────────────

    @Test
    void getGroupMembers_existingGroup_returnsList() throws Exception {
        List<GroupMemberDto> members = List.of(
                GroupMemberDto.builder().userId(1L).email("a@epam.com").joinedAt(LocalDateTime.now()).build(),
                GroupMemberDto.builder().userId(2L).email("b@epam.com").joinedAt(LocalDateTime.now()).build());

        when(groupService.getGroupMembers(1L)).thenReturn(members);

        mockMvc.perform(get("/api/v1/admin/groups/1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("a@epam.com"));
    }

    @Test
    void getGroupMembers_groupNotFound_returns404() throws Exception {
        when(groupService.getGroupMembers(99L))
                .thenThrow(new ResourceNotFoundException("Group not found with id: 99"));

        mockMvc.perform(get("/api/v1/admin/groups/99/members"))
                .andExpect(status().isNotFound());
    }

    // ─── GET /api/v1/admin/groups/{id}/stats ─────────────────────────────────

    @Test
    void getGroupStats_existingGroup_returnsStats() throws Exception {
        GroupStatsDto stats = GroupStatsDto.builder()
                .groupId(1L)
                .groupName("Alpha")
                .memberCount(5L)
                .build();

        when(groupService.getGroupStats(1L)).thenReturn(stats);

        mockMvc.perform(get("/api/v1/admin/groups/1/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupId").value(1))
                .andExpect(jsonPath("$.groupName").value("Alpha"))
                .andExpect(jsonPath("$.memberCount").value(5));
    }

    @Test
    void getGroupStats_groupNotFound_returns404() throws Exception {
        when(groupService.getGroupStats(99L))
                .thenThrow(new ResourceNotFoundException("Group not found with id: 99"));

        mockMvc.perform(get("/api/v1/admin/groups/99/stats"))
                .andExpect(status().isNotFound());
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private GroupDto groupDto(Long id, String name) {
        return GroupDto.builder()
                .id(id)
                .name(name)
                .description("Test description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}

