package com.epam.codevalservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupStatsDto {

    private Long groupId;

    private String groupName;

    private long memberCount;
}

