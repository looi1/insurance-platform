package com.example.claims.question;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(QuestionController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class QuestionControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();
    private static final UUID QUESTION_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionService questionService;

    @Test
    void officerCanAsk() throws Exception {
        ask("OFFICER", "Was anyone hurt?").andExpect(status().isCreated());

        verify(questionService).ask(USER_ID, CLAIM_ID, "Was anyone hurt?");
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLAIMANT", "MANAGER"})
    void onlyOfficersCanAsk(String role) throws Exception {
        ask(role, "Was anyone hurt?").andExpect(status().isForbidden());

        verifyNoInteractions(questionService);
    }

    @Test
    void questionCannotBeBlank() throws Exception {
        ask("OFFICER", " ").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    void claimantCanAnswer() throws Exception {
        answer("CLAIMANT").andExpect(status().isOk());

        verify(questionService).answer(USER_ID, CLAIM_ID, QUESTION_ID, "No");
    }

    @ParameterizedTest
    @ValueSource(strings = {"OFFICER", "MANAGER"})
    void onlyClaimantsCanAnswer(String role) throws Exception {
        answer(role).andExpect(status().isForbidden());

        verifyNoInteractions(questionService);
    }

    @Test
    void officerViewIsCheckedAgainstTheirAssignments() throws Exception {
        mockMvc.perform(get("/api/staff/claims/{id}/questions", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isOk());

        verify(questionService).getQuestionsAsOfficer(USER_ID, CLAIM_ID);
    }

    private ResultActions ask(String role, String question) throws Exception {
        return mockMvc.perform(post("/api/staff/claims/{id}/questions", CLAIM_ID)
                .with(userWithRole(role))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\": \"" + question + "\"}"));
    }

    private ResultActions answer(String role) throws Exception {
        return mockMvc.perform(post("/api/claims/{id}/questions/{questionId}/answer", CLAIM_ID, QUESTION_ID)
                .with(userWithRole(role))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answer\": \"No\"}"));
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
