package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Filters abusive, spammy, promotional, or identity-leaking content before letters enter the exchange.
 */
@Service
public class ModerationService {

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)(https?://\\S+|www\\.\\S+|\\b[a-z0-9-]+\\.(com|net|org|io|co|xyz|ru|biz|info)(/\\S*)?\\b)"
    );
    private static final Pattern EMAIL_IN_TEXT_PATTERN = Pattern.compile(
            "(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(?:\\+?\\d{1,3}[\\s.-]?)?(?:\\(\\d{3}\\)|\\d{3})[\\s.-]?\\d{3}[\\s.-]?\\d{4}"
    );
    private static final Pattern REPEATED_CHAR_PATTERN = Pattern.compile("(.)\\1{9,}");
    private static final Pattern EXCESSIVE_NEWLINES_PATTERN = Pattern.compile("\\n{3,}");
    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile("[ \\t]{2,}");

    private static final List<Pattern> BLOCKED_PATTERNS = List.of(
            Pattern.compile("(?i)\\b(kill\\s+yourself|kys|end\\s+your\\s+life|commit\\s+suicide)\\b"),
            Pattern.compile("(?i)\\b(fuck|fucking|motherfucker|shithead|bitch|asshole|cunt|whore|slut|retard)\\b"),
            Pattern.compile("(?i)\\b(nigger|faggot|kike|spic|chink)\\b"),
            Pattern.compile("(?i)\\b(buy\\s+now|click\\s+here|free\\s+crypto|whatsapp\\s+me|telegram\\s+me|dm\\s+me\\s+at|venmo|cashapp)\\b")
    );

    private final AppProperties properties;

    public ModerationService(AppProperties properties) {
        this.properties = properties;
    }

    public ModerationResult evaluateLetter(String rawContent) {
        String normalized = normalizeText(rawContent);
        int min = properties.getLetter().getMinLength();
        int max = properties.getLetter().getMaxLength();

        if (normalized.length() < min) {
            return ModerationResult.rejected(
                    "Your letter is " + normalized.length() + " characters. Please write at least "
                            + min + " characters so it feels like a warm note to a stranger."
            );
        }
        if (normalized.length() > max) {
            return ModerationResult.rejected(
                    "Your letter is " + normalized.length() + " characters. Please keep it within "
                            + max + " characters."
            );
        }

        ModerationResult commonCheck = checkSafetyAndPrivacy(normalized, "letter");
        if (!commonCheck.approved()) {
            return commonCheck;
        }

        long distinctAlnum = normalized.chars()
                .filter(Character::isLetterOrDigit)
                .map(Character::toLowerCase)
                .distinct()
                .count();
        if (distinctAlnum < 10) {
            return ModerationResult.rejected("Please write a genuine message rather than repeated characters.");
        }

        return ModerationResult.approved(normalized);
    }

    public ModerationResult evaluateNoteToSelf(String rawNote) {
        if (rawNote == null || rawNote.isBlank()) {
            return ModerationResult.approved(null);
        }
        String normalized = normalizeText(rawNote);
        int max = properties.getLetter().getNoteToSelfMaxLength();
        if (normalized.length() > max) {
            return ModerationResult.rejected(
                    "Your note to yourself must be " + max + " characters or fewer."
            );
        }
        for (Pattern pattern : BLOCKED_PATTERNS) {
            if (pattern.matcher(normalized).find()) {
                return ModerationResult.rejected(
                        "Please keep your note gentle and free from harmful or abusive language."
                );
            }
        }
        return ModerationResult.approved(normalized);
    }

    private ModerationResult checkSafetyAndPrivacy(String normalized, String label) {
        if (URL_PATTERN.matcher(normalized).find()) {
            return ModerationResult.rejected(
                    "Links and website URLs aren't allowed in " + label + "s, to keep strangers safe from spam."
            );
        }
        if (EMAIL_IN_TEXT_PATTERN.matcher(normalized).find() || PHONE_PATTERN.matcher(normalized).find()) {
            return ModerationResult.rejected(
                    "Please don't include email addresses or phone numbers in your " + label
                            + " — anonymity keeps this exchange safe and magical."
            );
        }
        if (REPEATED_CHAR_PATTERN.matcher(normalized).find()) {
            return ModerationResult.rejected(
                    "Your " + label + " looks like it contains repeated spam characters. Please write a genuine note."
            );
        }
        for (Pattern pattern : BLOCKED_PATTERNS) {
            if (pattern.matcher(normalized).find()) {
                return ModerationResult.rejected(
                        "Your " + label + " triggered our kindness & safety filter. Please rephrase with care."
                );
            }
        }
        return ModerationResult.approved(normalized);
    }

    public String normalizeText(String raw) {
        if (raw == null) {
            return "";
        }
        String unixNewlines = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        String collapsedSpaces = MULTI_SPACE_PATTERN.matcher(unixNewlines).replaceAll(" ");
        return EXCESSIVE_NEWLINES_PATTERN.matcher(collapsedSpaces).replaceAll("\n\n");
    }

    public record ModerationResult(boolean approved, String normalizedContent, String rejectionReason) {
        public static ModerationResult approved(String normalizedContent) {
            return new ModerationResult(true, normalizedContent, null);
        }

        public static ModerationResult rejected(String reason) {
            return new ModerationResult(false, null, reason);
        }
    }
}
