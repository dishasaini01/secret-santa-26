package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailTemplateAndRetentionTest {

    @Mock
    private LetterAssignmentRepository assignmentRepository;

    @Mock
    private LetterSubmissionRepository submissionRepository;

    @Test
    void emailTemplateEscapesHtmlAndOmitsSenderIdentity() {
        AppProperties props = new AppProperties();
        props.setPublicUrl("https://dearstranger.christmas");
        EmailTemplateService templateService = new EmailTemplateService(props);

        String html = templateService.renderHtml(
                "Warm wishes <script>alert(1)</script>\n\nStay kind.",
                "Remember to rest.",
                "abc-token"
        );

        assertThat(html).doesNotContain("<script>alert(1)</script>");
        assertThat(html).contains("&lt;script&gt;alert(1)&lt;/script&gt;");
        assertThat(html).contains("https://dearstranger.christmas/letter/abc-token");
        assertThat(html).contains("Remember to rest.");
    }

    @Test
    void retentionPurgeOnlyRunsAfterDeleteAtUnlessForced() {
        AppProperties props = new AppProperties();
        props.getRetention().setDeleteAt(Instant.parse("2027-01-15T00:00:00Z"));
        Clock beforePurge = Clock.fixed(Instant.parse("2027-01-10T00:00:00Z"), ZoneOffset.UTC);

        DataRetentionService service = new DataRetentionService(
                assignmentRepository, submissionRepository, props, beforePurge);

        DataRetentionService.PurgeResult skipped = service.purgeExpiredData(false);
        assertThat(skipped.executed()).isFalse();
        verify(assignmentRepository, never()).deleteAllInBatch();

        when(assignmentRepository.count()).thenReturn(3L);
        when(submissionRepository.count()).thenReturn(3L);
        Clock afterPurge = Clock.fixed(Instant.parse("2027-01-16T00:00:00Z"), ZoneOffset.UTC);
        DataRetentionService dueService = new DataRetentionService(
                assignmentRepository, submissionRepository, props, afterPurge);

        DataRetentionService.PurgeResult executed = dueService.purgeExpiredData(false);
        assertThat(executed.executed()).isTrue();
        assertThat(executed.submissionsDeleted()).isEqualTo(3L);
        assertThat(executed.assignmentsDeleted()).isEqualTo(3L);
        verify(assignmentRepository).deleteAllInBatch();
        verify(submissionRepository).deleteAllInBatch();
    }
}
