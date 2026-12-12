package com.dearstranger.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String publicUrl = "http://localhost:3000";
    private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:3000"));
    private Submissions submissions = new Submissions();
    private Delivery delivery = new Delivery();
    private Retention retention = new Retention();
    private Email email = new Email();
    private Admin admin = new Admin();
    private Privacy privacy = new Privacy();
    private Letter letter = new Letter();

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public Submissions getSubmissions() {
        return submissions;
    }

    public void setSubmissions(Submissions submissions) {
        this.submissions = submissions;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public Retention getRetention() {
        return retention;
    }

    public void setRetention(Retention retention) {
        this.retention = retention;
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Privacy getPrivacy() {
        return privacy;
    }

    public void setPrivacy(Privacy privacy) {
        this.privacy = privacy;
    }

    public Letter getLetter() {
        return letter;
    }

    public void setLetter(Letter letter) {
        this.letter = letter;
    }

    public static class Submissions {
        private Instant closeAt = Instant.parse("2026-12-24T23:59:59Z");

        public Instant getCloseAt() {
            return closeAt;
        }

        public void setCloseAt(Instant closeAt) {
            this.closeAt = closeAt;
        }
    }

    public static class Delivery {
        private Instant sendAt = Instant.parse("2026-12-25T08:00:00Z");
        private int batchSize = 50;
        private int maxRetries = 3;

        public Instant getSendAt() {
            return sendAt;
        }

        public void setSendAt(Instant sendAt) {
            this.sendAt = sendAt;
        }

        public int getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }
    }

    public static class Retention {
        private Instant deleteAt = Instant.parse("2027-01-15T00:00:00Z");

        public Instant getDeleteAt() {
            return deleteAt;
        }

        public void setDeleteAt(Instant deleteAt) {
            this.deleteAt = deleteAt;
        }
    }

    public static class Email {
        private String provider = "console";
        private String fromAddress = "Dear Stranger <hello@dearstranger.christmas>";
        private String resendApiKey = "";
        private String brevoApiKey = "";

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getFromAddress() {
            return fromAddress;
        }

        public void setFromAddress(String fromAddress) {
            this.fromAddress = fromAddress;
        }

        public String getResendApiKey() {
            return resendApiKey;
        }

        public void setResendApiKey(String resendApiKey) {
            this.resendApiKey = resendApiKey;
        }

        public String getBrevoApiKey() {
            return brevoApiKey;
        }

        public void setBrevoApiKey(String brevoApiKey) {
            this.brevoApiKey = brevoApiKey;
        }
    }

    public static class Admin {
        private String apiKey = "";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }
    }

    public static class Privacy {
        private String hashSalt = "dear-stranger-dev-salt-change-in-prod";

        public String getHashSalt() {
            return hashSalt;
        }

        public void setHashSalt(String hashSalt) {
            this.hashSalt = hashSalt;
        }
    }

    public static class Letter {
        private int minLength = 100;
        private int maxLength = 1000;
        private int noteToSelfMaxLength = 500;

        public int getMinLength() {
            return minLength;
        }

        public void setMinLength(int minLength) {
            this.minLength = minLength;
        }

        public int getMaxLength() {
            return maxLength;
        }

        public void setMaxLength(int maxLength) {
            this.maxLength = maxLength;
        }

        public int getNoteToSelfMaxLength() {
            return noteToSelfMaxLength;
        }

        public void setNoteToSelfMaxLength(int noteToSelfMaxLength) {
            this.noteToSelfMaxLength = noteToSelfMaxLength;
        }
    }
}
