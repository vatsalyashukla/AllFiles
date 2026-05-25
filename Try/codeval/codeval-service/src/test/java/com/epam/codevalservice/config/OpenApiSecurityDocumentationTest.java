package com.epam.codevalservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiSecurityDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiDocs_markAdminQuestionEndpointsAsBearerProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['paths']['/api/v1/questions']['get']['security']").isArray())
                .andExpect(jsonPath("$['paths']['/api/v1/questions']['get']['security'][0].bearerAuth").isArray());
    }

    @Test
    void apiDocs_markAssessmentEndpointsAsBearerProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['paths']['/api/v1/assessments']['get']['security']").isArray())
                .andExpect(jsonPath("$['paths']['/api/v1/assessments']['get']['security'][0].bearerAuth").isArray());
    }

    @Test
    void apiDocs_markSubmissionDetailAsBearerProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions/{submissionId}']['get']['security']").isArray())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions/{submissionId}']['get']['security'][0].bearerAuth").isArray());
    }

    @Test
    void apiDocs_markSubmissionListAsBearerProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions']['get']['security']").isArray())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions']['get']['security'][0].bearerAuth").isArray());
    }

    @Test
    void apiDocs_markSubmissionDeleteAsBearerProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions/{submissionId}']['delete']['security']").isArray())
                .andExpect(jsonPath("$['paths']['/api/v1/submissions/{submissionId}']['delete']['security'][0].bearerAuth").isArray());
    }
}

