package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ModerationServiceTest {

    private ModerationService moderationService;

    @BeforeEach
    void setUp() {
        moderationService = new ModerationService(new AppProperties());
    }

    @Test
    void acceptsThoughtfulKindLetterWithinBounds() {
        String valid = "Hey stranger, I hope this December brings you a quiet morning with warm tea and the reminder that you are doing better than you think.";
        ModerationService.ModerationResult result = moderationService.evaluateLetter(valid);

        assertThat(result.approved()).isTrue();
        assertThat(result.normalizedContent()).isEqualTo(valid);
        assertThat(result.rejectionReason()).isNull();
    }

    @Test
    void rejectsLetterUnderMinimumLength() {
        ModerationService.ModerationResult result = moderationService.evaluateLetter("Merry Christmas stranger!");

        assertThat(result.approved()).isFalse();
        assertThat(result.rejectionReason()).contains("at least 100 characters");
    }

    @Test
    void rejectsUrlsAndEmbeddedEmailAddresses() {
        String withUrl = "Hey stranger, I really wanted to share something encouraging with you today so please check out https://spam.example.com for more details and warmth.";
        String withEmail = "Hey stranger, you seem really thoughtful and I hope we can stay in touch after Christmas! Write me back anytime at personal.name@example.com!";

        assertThat(moderationService.evaluateLetter(withUrl).approved()).isFalse();
        assertThat(moderationService.evaluateLetter(withEmail).approved()).isFalse();
    }

    @Test
    void rejectsAbusiveLanguage() {
        String abusive = "You are a complete asshole and nobody cares about you this holiday season, I just wanted to send this useless garbage message across.";

        ModerationService.ModerationResult result = moderationService.evaluateLetter(abusive);
        assertThat(result.approved()).isFalse();
        assertThat(result.rejectionReason()).contains("safety filter");
    }

    @Test
    void evaluatesOptionalNoteToSelfCleanly() {
        assertThat(moderationService.evaluateNoteToSelf(null).approved()).isTrue();
        assertThat(moderationService.evaluateNoteToSelf("   ").normalizedContent()).isNull();
        assertThat(moderationService.evaluateNoteToSelf("Be gentler with yourself next year.").approved()).isTrue();
    }
}
