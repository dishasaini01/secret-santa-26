package com.dearstranger.controller;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.ReactionType;
import com.dearstranger.dto.ProjectStatsResponse;
import com.dearstranger.dto.ReactionResponse;
import com.dearstranger.dto.SubmitLetterResponse;
import com.dearstranger.service.DataRetentionService;
import com.dearstranger.service.EmailDeliveryService;
import com.dearstranger.service.LetterService;
import com.dearstranger.service.MatchingService;
import com.dearstranger.service.exception.DuplicateSubmissionException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {LetterController.class, AdminController.class})
@TestPropertySource(properties = "app.admin.api-key=test-secret-key")
class LetterControllerTest {

    @TestConfiguration
    static class TestClockConfig {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LetterService letterService;

    @MockitoBean
    private MatchingService matchingService;

    @MockitoBean
    private EmailDeliveryService emailDeliveryService;

    @MockitoBean
    private DataRetentionService dataRetentionService;

    @Test
    void getStatsReturnsPublicCounts() throws Exception {
        when(letterService.getStats()).thenReturn(new ProjectStatsResponse(
                18L,
                4L,
                true,
                Instant.parse("2026-12-24T23:59:59Z"),
                Instant.parse("2026-12-25T08:00:00Z"),
                Instant.parse("2027-01-15T00:00:00Z")
        ));

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLetters").value(18))
                .andExpect(jsonPath("$.totalReactions").value(4))
                .andExpect(jsonPath("$.submissionsOpen").value(true));
    }

    @Test
    void postLetterReturns201AndConfirmationMessage() throws Exception {
        String body = """
                {
                  "content": "Dear stranger, I hope this Christmas finds you feeling safe, seen, and surrounded by small quiet joys that carry you into the new year.",
                  "email": "stranger@example.com"
                }
                """;
        when(letterService.submitLetter(any())).thenReturn(new SubmitLetterResponse(
                "Your letter is going somewhere. A stranger will read your words this Christmas. Now, all you have to do is wait for yours.",
                "receipt-abc",
                Instant.parse("2026-12-25T08:00:00Z"),
                Instant.parse("2027-01-15T00:00:00Z"),
                19L
        ));

        mockMvc.perform(post("/api/letters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiptToken").value("receipt-abc"))
                .andExpect(jsonPath("$.totalLettersWaiting").value(19));
    }

    @Test
    void postLetterReturns409OnDuplicateEmail() throws Exception {
        when(letterService.submitLetter(any()))
                .thenThrow(new DuplicateSubmissionException("Already submitted."));

        mockMvc.perform(post("/api/letters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"Some valid letter text.","email":"dup@example.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_EMAIL"));
    }

    @Test
    void postReactionRecordsReaction() throws Exception {
        when(letterService.reactToLetter("tok-1", ReactionType.MADE_MY_DAY))
                .thenReturn(new ReactionResponse(
                        ReactionType.MADE_MY_DAY,
                        Instant.parse("2026-12-25T10:00:00Z"),
                        "Your anonymous warmth has been recorded."
                ));

        mockMvc.perform(post("/api/letters/tok-1/reaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reaction":"MADE_MY_DAY"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reaction").value("MADE_MY_DAY"));
    }

    @Test
    void adminEndpointRequiresValidAdminKey() throws Exception {
        mockMvc.perform(post("/api/admin/run-matching?force=true"))
                .andExpect(status().isForbidden());
    }
}
